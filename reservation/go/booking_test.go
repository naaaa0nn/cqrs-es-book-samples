package booking

import (
	"errors"
	"testing"
)

var (
	room   = SlotID{"room-a"}
	first  = ReservationID{"r-1"}
	second = ReservationID{"r-2"}
	host   = Organizer{"勉強会"}
)

func setup(t *testing.T) *Bookings {
	t.Helper()
	b := NewBookings()
	must(t, b.CreateSlot(room, Capacity{1}))
	must(t, b.Request(first, room, host))
	return b
}

func must(t *testing.T, err error) {
	t.Helper()
	if err != nil {
		t.Fatal(err)
	}
}

func claim(t *testing.T, b *Bookings, id ReservationID) ClaimResult {
	t.Helper()
	result, err := b.Claim(id)
	must(t, err)
	return result
}

// TestCancelReplayAndProjection は取消の復元、二重取消の拒否、予約一覧と残席が別々に進むことを確かめる。
func TestCancelReplayAndProjection(t *testing.T) {
	b := setup(t)
	claimResult := claim(t, b, first)
	must(t, b.ResolveClaim(claimResult))
	must(t, b.Approve(first))
	view := NewProjection()
	must(t, view.RefreshReservation(b, first))
	must(t, view.RefreshSlot(b, room))
	must(t, b.Cancel(first))
	if view.reservations[first].Status != approved || view.remaining[room] != (Capacity{0}) {
		t.Fatal("投影が更新前に変化しました")
	}

	history, version := b.reservations.Load(first)
	restored := Rehydrate(history)
	if version != 4 || restored.status != cancelled || len(restored.pending) != 0 {
		t.Fatalf("取消の復元 = %+v, 版 %d", restored, version)
	}
	if err := b.Cancel(first); !errors.Is(err, ErrAlreadyCancelled) {
		t.Fatalf("二重取消 = %v", err)
	}
	if _, version := b.reservations.Load(first); version != 4 {
		t.Fatalf("二重取消後の版 = %d", version)
	}
	must(t, view.RefreshReservation(b, first))
	must(t, view.RefreshSlot(b, room))
	if view.reservations[first].Status != cancelled || view.remaining[room] != (Capacity{0}) {
		t.Fatalf("枠を返す前の投影 = %+v", view)
	}
	must(t, b.ReleaseClosed(first))
	must(t, b.ReleaseClosed(first))
	must(t, view.RefreshSlot(b, room))
	if view.reservations[first] != (ReservationView{host, cancelled}) || view.remaining[room] != (Capacity{1}) {
		t.Fatalf("取消と解放の投影 = %+v", view)
	}
	if _, version := b.slots.Load(room); version != 3 {
		t.Fatalf("枠の解放が重複しました。版 %d", version)
	}
}

// TestLateClaimIsCompensated は取消が受理に先行した場合に、遅れて届いた確保結果から席を一度だけ返すことを確かめる。
func TestLateClaimIsCompensated(t *testing.T) {
	b := setup(t)
	result := claim(t, b, first)
	must(t, b.Cancel(first))
	must(t, b.ResolveClaim(result))
	must(t, b.ResolveClaim(result))
	history, version := b.slots.Load(room)
	if version != 3 || len(restoreSlot(history).holders) != 0 {
		t.Fatalf("確保、補償後の履歴 = %v", history)
	}
	historyOfBooking, _ := b.reservations.Load(first)
	if Rehydrate(historyOfBooking).status != cancelled {
		t.Fatal("遅れて届いた結果で予約が復活しました")
	}
}

// TestFullAndReject は満席時に失敗を投影し、枠確保済みの予約を却下すると空きが戻ることを確かめる。
func TestFullAndReject(t *testing.T) {
	b := setup(t)
	must(t, b.ResolveClaim(claim(t, b, first)))
	must(t, b.Request(second, room, host))
	result := claim(t, b, second)
	if result.outcome != full {
		t.Fatalf("二件目の結果 = %+v", result)
	}
	must(t, b.ResolveClaim(result))
	must(t, b.Reject(first))
	must(t, b.ReleaseClosed(first))
	view := NewProjection()
	must(t, view.RefreshSlot(b, room))
	must(t, view.RefreshReservation(b, second))
	if view.remaining[room] != (Capacity{1}) || view.reservations[second].Status != failed {
		t.Fatalf("満席拒否と解放の投影 = %+v", view)
	}
}

// TestConcurrentCancelConflicts は同じ予約の同じ期待版から判断した二つの取消が、片方だけ保存されることを確かめる。
func TestConcurrentCancelConflicts(t *testing.T) {
	b := setup(t)
	must(t, b.ResolveClaim(claim(t, b, first)))
	must(t, b.Approve(first))
	history, version := b.reservations.Load(first)
	left, right := Rehydrate(history), Rehydrate(history)
	must(t, left.Cancel())
	must(t, right.Cancel())
	assertOneConflict(t,
		func() error { return b.reservations.Append(first, version, left.pending) },
		func() error { return b.reservations.Append(first, version, right.pending) },
	)
	if _, current := b.reservations.Load(first); current != 4 {
		t.Fatalf("取消競合後の版 = %d", current)
	}
	if err := b.Cancel(first); !errors.Is(err, ErrAlreadyCancelled) {
		t.Fatalf("再読込後の二重取消 = %v", err)
	}
}

// TestConcurrentClaimsConflictOnLastSeat は最後の一席を読んだ二つの確保の片方が競合し、再読込後は満席になることを確かめる。
func TestConcurrentClaimsConflictOnLastSeat(t *testing.T) {
	b := setup(t)
	history, version := b.slots.Load(room)
	left, right := restoreSlot(history), restoreSlot(history)
	if left.Claim(first) != claimed || right.Claim(second) != claimed {
		t.Fatal("両方の作業が同じ空席を読める想定です")
	}
	assertOneConflict(t,
		func() error { return b.slots.Append(room, version, left.pending) },
		func() error { return b.slots.Append(room, version, right.pending) },
	)
	history, version = b.slots.Load(room)
	slot := restoreSlot(history)
	if version != 2 || len(slot.holders) != 1 {
		t.Fatalf("確保競合後の履歴 = %v", history)
	}
	loser := first
	if _, held := slot.holders[first]; held {
		loser = second
	}
	if slot.Claim(loser) != full {
		t.Fatal("競合後に復元した枠には空きがありません")
	}
}

func assertOneConflict(t *testing.T, left, right func() error) {
	t.Helper()
	start := make(chan struct{})
	results := make(chan error, 2)
	for _, save := range []func() error{left, right} {
		go func() {
			<-start
			results <- save()
		}()
	}
	close(start)
	firstResult, secondResult := <-results, <-results
	if firstResult == nil && errors.Is(secondResult, ErrConflict) {
		return
	}
	if secondResult == nil && errors.Is(firstResult, ErrConflict) {
		return
	}
	t.Fatalf("並行保存 = %v, %v", firstResult, secondResult)
}

// TestCurrentRowRestoresWithoutAudit は状態保存で監査記録なしに現在行から復元し、古い期待版の取消を拒むことを確かめる。
func TestCurrentRowRestoresWithoutAudit(t *testing.T) {
	row := CurrentRow{status: approved, version: 3}
	must(t, row.Cancel(3))
	if len(row.audit) != 1 || row.version != 4 {
		t.Fatalf("状態保存の行と監査 = %+v", row)
	}
	readCopy := CurrentRow{status: row.status, version: row.version}
	if readCopy.RestoreStatus() != cancelled {
		t.Fatal("現在行だけから取消済みを復元できません")
	}
	if err := readCopy.Cancel(3); !errors.Is(err, ErrConflict) {
		t.Fatalf("現在行で古い版を使った取消 = %v", err)
	}
}
