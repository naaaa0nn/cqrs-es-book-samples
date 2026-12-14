package projection

import (
	"errors"
	"testing"
)

// TestCatchUp は枠の残席を中断地点から復元できる条件を確かめる。
func TestCatchUp(t *testing.T) {
	const firstRun = 980
	history := make([]seatAvailabilityEvent, 1000)
	history[0] = seatAvailabilityEvent{seatChange: 981} // 定員 981 の枠を作成
	for i := 1; i <= firstRun; i++ {
		// 全体位置 2〜981 のうち、予約受付の行を除いて一席ずつ確保する。
		history[i] = seatAvailabilityEvent{seatChange: -1}
	}
	history[978] = seatAvailabilityEvent{} // 全体位置 979 は予約の受付。残席は変わらない。
	// 全体位置 982〜1000 は残席を変えないイベント。
	want := checkpoint{remaining: 2, position: 1000}

	var full checkpoint
	if err := catchUp(history, full, func(next checkpoint) error {
		full = next
		return nil
	}); err != nil || full != want {
		t.Fatalf("全件から作った結果 = %+v, err = %v, 期待 = %+v", full, err, want)
	}

	var saved checkpoint
	if err := catchUp(history[:firstRun], saved, func(next checkpoint) error {
		saved = next
		return nil
	}); err != nil {
		t.Fatal(err)
	}
	at980 := saved
	wantAt980 := checkpoint{remaining: 3, position: 980}
	if at980 != wantAt980 {
		t.Fatalf("980 件反映後 = %+v, 期待 = %+v", at980, wantAt980)
	}

	t.Run("980件時点から20件だけ読む", func(t *testing.T) {
		resumed := at980
		reads := 0
		err := catchUp(history, resumed, func(next checkpoint) error {
			resumed = next
			reads++
			return nil
		})
		if err != nil || resumed != full || reads != 20 {
			t.Fatalf("再開後 = %+v, 処理件数 = %d, err = %v", resumed, reads, err)
		}
	})

	t.Run("確定に失敗したら残席も処理位置も進まない", func(t *testing.T) {
		saved := at980
		interrupted := errors.New("確定直前に停止")
		err := catchUp(history, saved, func(next checkpoint) error {
			if next.position == 981 {
				return interrupted
			}
			saved = next
			return nil
		})
		if !errors.Is(err, interrupted) || saved != at980 {
			t.Fatalf("停止時 = %+v, err = %v, 期待する確定済みの組 = %+v", saved, err, at980)
		}
		if err := catchUp(history, saved, func(next checkpoint) error {
			saved = next
			return nil
		}); err != nil || saved != full {
			t.Fatalf("再開後 = %+v, err = %v, 期待 = %+v", saved, err, full)
		}
	})

	t.Run("片方を確定して停止すると二重反映か取りこぼしになる", func(t *testing.T) {
		next := at980.apply(history[firstRun])
		for _, scenario := range []struct {
			name  string
			saved checkpoint
			want  int
		}{
			{"投影だけを確定", checkpoint{remaining: next.remaining, position: at980.position}, 1},
			{"位置だけを確定", checkpoint{remaining: at980.remaining, position: next.position}, 3},
		} {
			t.Run(scenario.name, func(t *testing.T) {
				saved := scenario.saved
				err := catchUp(history, saved, func(next checkpoint) error {
					saved = next
					return nil
				})
				if err != nil || saved.remaining != scenario.want || saved.position != full.position {
					t.Fatalf("再開後 = %+v, err = %v, 期待する残席 = %d", saved, err, scenario.want)
				}
			})
		}
	})
}
