package chapter04

import (
	"errors"
	"reflect"
	"testing"
)

// TestHelpfulWriteBoundary は評価を文書単位と利用者単位にした場合の競合範囲と、遅れて進む件数投影を確かめる。
func TestHelpfulWriteBoundary(t *testing.T) {
	combined := NewDocumentWithHelpful()
	aliceVersion, bobVersion := combined.Version(), combined.Version()
	if err := combined.SaveToggle(aliceVersion, "u-1"); err != nil {
		t.Fatal(err)
	}
	if err := combined.SaveToggle(bobVersion, "u-2"); !errors.Is(err, ErrConflict) {
		t.Fatalf("同じ文書の古い版での保存 = %v", err)
	}

	store := NewHelpfulStore()
	firstKey := HelpfulKey{Document: "doc-1", User: "u-1"}
	first := store.LoadHelpful(firstKey)
	stale := store.LoadHelpful(firstKey)
	second := store.LoadHelpful(HelpfulKey{Document: "doc-1", User: "u-2"})
	p := NewHelpfulProjection()
	for _, vote := range []*Helpful{first, second} {
		vote.Toggle()
		if err := store.Save(vote); err != nil {
			t.Fatal(err)
		}
	}
	stale.Toggle()
	if err := store.Save(stale); !errors.Is(err, ErrConflict) {
		t.Fatalf("同じ評価の古い版での保存 = %v", err)
	}
	if got := p.Count("doc-1"); got != 0 {
		t.Fatalf("投影前の件数 = %d", got)
	}
	p.CatchUp(store)
	if got := p.Count("doc-1"); got != 2 {
		t.Fatalf("投影後の件数 = %d", got)
	}
	first = store.LoadHelpful(firstKey)
	if err := first.Unmark(); err != nil {
		t.Fatal(err)
	}
	if err := store.Save(first); err != nil {
		t.Fatal(err)
	}
	first = store.LoadHelpful(firstKey)
	if err := first.Unmark(); !errors.Is(err, ErrAlreadyUnmarked) || len(first.pending) != 0 {
		t.Fatalf("二重解除: error=%v pending=%v", err, first.pending)
	}
	p.CatchUp(store)
	p.CatchUp(store)
	if got := p.Count("doc-1"); got != 1 {
		t.Fatalf("解除後の件数 = %d", got)
	}
}

// TestTransfer は入金失敗後の返金と、返金不要な引き落とし拒否を、各時点の残高と履歴で確かめる。
func TestTransfer(t *testing.T) {
	tests := []struct {
		name          string
		initialSource Yen
		closed        bool
		want          []TransferStage
		balanceAfter  [][2]Yen
	}{
		{"完了", 100, false, []TransferStage{debited, credited, completed}, [][2]Yen{{70, 20}, {70, 50}, {70, 50}}},
		{"入金失敗後に返金", 100, true, []TransferStage{debited, creditFailed, refunded, failed}, [][2]Yen{{70, 20}, {70, 20}, {100, 20}, {100, 20}}},
		{"残高不足", 10, false, []TransferStage{debitFailed, failed}, [][2]Yen{{10, 20}, {10, 20}}},
	}
	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			b := NewTransferBook(map[AccountID]Account{
				"a-1": {Balance: tt.initialSource},
				"a-2": {Balance: 20, Closed: tt.closed},
			})
			if err := b.Register(Transfer{ID: "tx-1", From: "a-1", To: "a-2", Amount: 30}); err != nil {
				t.Fatal(err)
			}
			want := []TransferEvent{{ID: "tx-1", Stage: registered}}
			for i, stage := range tt.want {
				if advanced, err := b.Step("tx-1"); !advanced || err != nil {
					t.Fatalf("手順 %d: advanced=%v error=%v", i, advanced, err)
				}
				if got := [2]Yen{b.Balance("a-1"), b.Balance("a-2")}; got != tt.balanceAfter[i] {
					t.Fatalf("手順 %d: 残高=%v", i, got)
				}
				want = append(want, TransferEvent{ID: "tx-1", Stage: stage})
			}
			if advanced, err := b.Step("tx-1"); advanced || err != nil {
				t.Fatalf("終端後: advanced=%v error=%v", advanced, err)
			}
			if got := b.Events("tx-1"); !reflect.DeepEqual(got, want) {
				t.Fatalf("事実の列 = %v, want %v", got, want)
			}
		})
	}
}
