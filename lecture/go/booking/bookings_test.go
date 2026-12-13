package booking

import (
	"errors"
	"slices"
	"testing"
	"time"

	"github.com/naaaa0nn/cqrs-es-book-samples/lecture/go/reservation"
)

const reservationID = "r-1"

func morning(hour, minute int) time.Time {
	return time.Date(2030, 4, 8, hour, minute, 0, 0, time.UTC)
}

func openBooking(t *testing.T) (*MemoryStore, Bookings) {
	t.Helper()
	store := NewMemoryStore()
	bookings := NewBookings(store)
	if err := bookings.Create(reservationID, morning(10, 0)); err != nil {
		t.Fatal(err)
	}
	return store, bookings
}

func readBooking(t *testing.T, store *MemoryStore, wantVersion Version, wantEvents ...reservation.Event) reservation.Reservation {
	t.Helper()
	history, version, err := store.Load(reservationID)
	if err != nil || version != wantVersion || !slices.Equal(history, wantEvents) {
		t.Fatalf("履歴 = %v、版 = %d、エラー = %v", history, version, err)
	}
	r, err := reservation.Rehydrate(history)
	if err != nil {
		t.Fatal(err)
	}
	return r
}

// TestAppendDecisions は通った判断ごとにイベントを一度の追記にすべて渡すことを確かめる。
func TestAppendDecisions(t *testing.T) {
	store := NewMemoryStore()
	var calls []appendCall
	bookings := NewBookings(appendHook{store, func(id string, version Version, events ...reservation.Event) error {
		calls = append(calls, appendCall{id, version, slices.Clone(events)})
		return store.Append(id, version, events...)
	}})

	for _, tc := range []struct {
		name     string
		expected Version
		events   []reservation.Event
		run      func() error
	}{
		{"作成", 0, []reservation.Event{reservation.Created{ID: reservationID, Start: morning(10, 0)}}, func() error {
			return bookings.Create(reservationID, morning(10, 0))
		}},
		{"変更と固定", 1, []reservation.Event{reservation.Rescheduled{Start: morning(11, 0)}, reservation.TimeFixed{}}, func() error {
			return bookings.RescheduleAndFix(reservationID, morning(11, 0), morning(9, 45))
		}},
		{"取消", 3, []reservation.Event{reservation.Cancelled{At: morning(10, 15)}}, func() error {
			return bookings.Cancel(reservationID, morning(10, 15))
		}},
	} {
		t.Run(tc.name, func(t *testing.T) {
			calls = nil
			if err := tc.run(); err != nil || len(calls) != 1 {
				t.Fatalf("結果 = %v、追記回数 = %d", err, len(calls))
			}
			requireAppend(t, calls[0], tc.expected, tc.events...)
		})
	}
}

// TestBookingLifecycle は予約の作成・復元・時刻固定・取消と、二重取消の拒否を確かめる。
func TestBookingLifecycle(t *testing.T) {
	store, bookings := openBooking(t)
	created := reservation.Created{ID: reservationID, Start: morning(10, 0)}
	r := readBooking(t, store, 1, created)
	if _, err := r.Cancel(morning(10, 0)); !errors.Is(err, reservation.ErrInvalidTime) {
		t.Fatalf("復元した開始時刻での取消 = %v", err)
	}
	if err := bookings.Create(reservationID, created.Start); !errors.Is(err, ErrConflict) {
		t.Fatalf("重複作成 = %v", err)
	}

	moved := reservation.Rescheduled{Start: morning(11, 0)}
	fixed := reservation.TimeFixed{}
	if err := bookings.RescheduleAndFix(reservationID, moved.Start, morning(9, 45)); err != nil {
		t.Fatal(err)
	}
	r = readBooking(t, store, 3, created, moved, fixed)
	if _, err := r.RescheduleAndFix(morning(12, 0), morning(10, 15)); !errors.Is(err, reservation.ErrAlreadyFixed) {
		t.Fatalf("時刻固定の復元後の変更 = %v", err)
	}
	cancelled := reservation.Cancelled{At: morning(10, 15)}
	if event, err := r.Cancel(cancelled.At); err != nil || event != cancelled {
		t.Fatalf("判断 = %v、エラー = %v、判断元 = %+v", event, err, r)
	}
	if event, err := r.Cancel(cancelled.At); err != nil || event != cancelled {
		t.Fatalf("判断後の同じ予約での取消 = %v、%v", event, err)
	}
	if err := bookings.Cancel(reservationID, cancelled.At); err != nil {
		t.Fatal(err)
	}
	if err := bookings.Cancel(reservationID, cancelled.At); !errors.Is(err, reservation.ErrAlreadyCancelled) {
		t.Fatalf("二重取消 = %v", err)
	}
	r = readBooking(t, store, 4, created, moved, fixed, cancelled)
	if _, err := r.Cancel(cancelled.At); !errors.Is(err, reservation.ErrAlreadyCancelled) {
		t.Fatalf("取消済みの履歴を復元した後の取消 = %v", err)
	}
}

// TestCommandRejection は予約の条件を満たさない依頼が履歴を変えないことを確かめる。
func TestCommandRejection(t *testing.T) {
	for _, tc := range []struct {
		name string
		run  func(Bookings) error
		want error
	}{
		{"開始時刻のない予約の作成", func(b Bookings) error {
			return b.Create("r-2", time.Time{})
		}, reservation.ErrInvalidReservation},
		{"開始と同時の取消", func(b Bookings) error {
			return b.Cancel(reservationID, morning(10, 0))
		}, reservation.ErrInvalidTime},
		{"変更後も固定には遅すぎる", func(b Bookings) error {
			return b.RescheduleAndFix(reservationID, morning(10, 10), morning(9, 45))
		}, reservation.ErrTooLateToFix},
		{"見つからない予約", func(b Bookings) error {
			return b.Cancel("missing", morning(9, 45))
		}, ErrNotFound},
	} {
		t.Run(tc.name, func(t *testing.T) {
			store, _ := openBooking(t)
			var calls []appendCall
			bookings := NewBookings(appendHook{store, func(id string, version Version, events ...reservation.Event) error {
				calls = append(calls, appendCall{id, version, slices.Clone(events)})
				return nil
			}})
			if err := tc.run(bookings); !errors.Is(err, tc.want) {
				t.Fatalf("結果 = %v、期待 = %v", err, tc.want)
			}
			if len(calls) != 0 {
				t.Fatalf("判断が通らない場合の追記 = %v", calls)
			}
			readBooking(t, store, 1, reservation.Created{ID: reservationID, Start: morning(10, 0)})
		})
	}
}

type appendCall struct {
	id      string
	version Version
	events  []reservation.Event
}

func requireAppend(t *testing.T, call appendCall, expected Version, events ...reservation.Event) {
	t.Helper()
	if call.id != reservationID || call.version != expected || !slices.Equal(call.events, events) {
		t.Fatalf("追記の入力 = %+v、期待する版 = %d、イベント = %v", call, expected, events)
	}
}

type appendHook struct {
	// MemoryStore は追記の競合を試す予約の履歴を保持する。
	*MemoryStore
	appendEvents func(string, Version, ...reservation.Event) error
}

// Append は追記の直前に競合や失敗を再現できるよう、テストで指定した処理を実行する。
func (s appendHook) Append(id string, expected Version, events ...reservation.Event) error {
	return s.appendEvents(id, expected, events...)
}

// TestCancelAfterConflict は競合後の取消が最新の開始時刻と取消状態で判断されることを確かめる。
func TestCancelAfterConflict(t *testing.T) {
	for _, tc := range []struct {
		name        string
		compete     func(Bookings) error
		want        error
		wantVersion Version
		wantEvents  []reservation.Event
		wantBases   []Version
	}{
		{
			name: "変更された開始時刻で再判断して取消",
			compete: func(b Bookings) error {
				return b.RescheduleAndFix(reservationID, morning(11, 0), morning(9, 45))
			},
			wantVersion: 4,
			wantEvents:  []reservation.Event{reservation.Rescheduled{Start: morning(11, 0)}, reservation.TimeFixed{}, reservation.Cancelled{At: morning(9, 50)}},
			wantBases:   []Version{1, 3},
		},
		{
			name: "変更後の開始時刻では取消が間に合わない",
			compete: func(b Bookings) error {
				return b.RescheduleAndFix(reservationID, morning(9, 49), morning(9, 15))
			},
			want:        reservation.ErrInvalidTime,
			wantVersion: 3,
			wantEvents:  []reservation.Event{reservation.Rescheduled{Start: morning(9, 49)}, reservation.TimeFixed{}},
			wantBases:   []Version{1},
		},
		{
			name: "先に取り消されていたら版を増やさない",
			compete: func(b Bookings) error {
				return b.Cancel(reservationID, morning(9, 47))
			},
			want:        reservation.ErrAlreadyCancelled,
			wantVersion: 2,
			wantEvents:  []reservation.Event{reservation.Cancelled{At: morning(9, 47)}},
			wantBases:   []Version{1},
		},
	} {
		t.Run(tc.name, func(t *testing.T) {
			store, other := openBooking(t)
			var bases []Version
			var competingErr error
			bookings := NewBookings(appendHook{store, func(id string, version Version, events ...reservation.Event) error {
				bases = append(bases, version)
				if len(bases) == 1 {
					competingErr = tc.compete(other)
					if competingErr != nil {
						return competingErr
					}
				}
				return store.Append(id, version, events...)
			}})
			err := bookings.Cancel(reservationID, morning(9, 50))
			if competingErr != nil {
				t.Fatalf("先行する操作の結果 = %v", competingErr)
			}
			if !errors.Is(err, tc.want) {
				t.Fatalf("競合後の結果 = %v、期待 = %v", err, tc.want)
			}
			if !slices.Equal(bases, tc.wantBases) {
				t.Fatalf("追記の期待版 = %v、期待 = %v", bases, tc.wantBases)
			}
			history := append([]reservation.Event{reservation.Created{ID: reservationID, Start: morning(10, 0)}}, tc.wantEvents...)
			readBooking(t, store, tc.wantVersion, history...)
		})
	}
}

// TestDiscardFailedAppend は追記に失敗した変更の破棄と、競合時の再試行の上限を確かめる。
func TestDiscardFailedAppend(t *testing.T) {
	errUnavailable := errors.New("ストア停止")
	for _, tc := range []struct {
		name  string
		err   error
		calls int
	}{
		{"競合以外は再試行しない", errUnavailable, 1},
		{"競合の再試行は一度まで", ErrConflict, 2},
	} {
		t.Run(tc.name, func(t *testing.T) {
			store, _ := openBooking(t)
			var calls []appendCall
			bookings := NewBookings(appendHook{store, func(id string, version Version, events ...reservation.Event) error {
				calls = append(calls, appendCall{id, version, slices.Clone(events)})
				return tc.err
			}})
			err := bookings.RescheduleAndFix(reservationID, morning(11, 0), morning(9, 45))
			if !errors.Is(err, tc.err) || len(calls) != tc.calls {
				t.Fatalf("結果 = %v、追記回数 = %d", err, len(calls))
			}
			for _, call := range calls {
				requireAppend(t, call, 1, reservation.Rescheduled{Start: morning(11, 0)}, reservation.TimeFixed{})
			}
			r := readBooking(t, store, 1, reservation.Created{ID: reservationID, Start: morning(10, 0)})
			if _, err := r.Cancel(morning(10, 15)); !errors.Is(err, reservation.ErrInvalidTime) {
				t.Fatalf("元の開始時刻を過ぎた取消の結果 = %v", err)
			}
			if _, err := r.RescheduleAndFix(morning(11, 0), morning(9, 45)); err != nil {
				t.Fatalf("失敗後に復元した予約の時刻変更と固定 = %v", err)
			}
		})
	}
}

// TestConcurrentAppendOnlyOneWins は同じ期待版で並行して追記した場合に、一方だけが確定することを確かめる。
func TestConcurrentAppendOnlyOneWins(t *testing.T) {
	store, _ := openBooking(t)
	results := make(chan error, 2)
	for _, minute := range []int{45, 50} {
		go func() {
			results <- store.Append(reservationID, 1, reservation.Cancelled{At: morning(9, minute)})
		}()
	}
	var successes, conflicts int
	for range 2 {
		switch err := <-results; {
		case err == nil:
			successes++
		case errors.Is(err, ErrConflict):
			conflicts++
		default:
			t.Fatal(err)
		}
	}
	history, version, err := store.Load(reservationID)
	if successes != 1 || conflicts != 1 || err != nil || version != 2 || len(history) != 2 {
		t.Fatalf("成功 %d、競合 %d、履歴 %v、版 %d、エラー %v", successes, conflicts, history, version, err)
	}
}
