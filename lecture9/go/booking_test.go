package reservation

import "testing"

func TestDelayedClaimResultReturnsOnlyTheCancelledReservationSeat(t *testing.T) {
	room := NewBookings(1, "r-1", "r-2")
	if !room.DeliverClaim("r-1") {
		t.Fatal("r-1 の確保が通らなかった")
	}
	room.Cancel("r-1")
	room.Cancel("r-1")
	if room.DeliverClaim("r-2") {
		t.Fatal("取消の確定だけで席が空いた")
	}

	room.DeliverClaimed("r-1")
	if !room.DeliverClaim("r-2") {
		t.Fatal("遅い確保結果を処理した後も席が空かなかった")
	}
	room.DeliverCancellation("r-1")
	room.DeliverClaimed("r-1")
	room.DeliverClaimed("r-2")

	if history := room.reservations["r-1"]; len(history) != 2 || history[1] != cancelled {
		t.Fatalf("r-1 の履歴 = %v", history)
	}
	if history := room.reservations["r-2"]; len(history) != 2 || history[1] != accepted {
		t.Fatalf("r-2 の履歴 = %v", history)
	}
	if seats := room.seats(); len(room.slot) != 3 || seats["r-1"] != closed || seats["r-2"] != held {
		t.Fatalf("枠履歴 = %v、席 = %v", room.slot, seats)
	}
}

func TestCancellationClosesSeatEvenBeforeDelayedClaimArrives(t *testing.T) {
	room := NewBookings(1, "r-1", "r-2")
	room.Cancel("r-1")
	room.DeliverCancellation("r-1")
	if room.DeliverClaim("r-1") {
		t.Fatal("解放後に古い確保指示が席を取った")
	}
	if !room.DeliverClaim("r-2") {
		t.Fatal("解放の記録が空席を消費した")
	}
}

func TestDelayedClaimCannotReacquireReleasedSeat(t *testing.T) {
	room := NewBookings(1, "r-1")
	if !room.DeliverClaim("r-1") {
		t.Fatal("r-1 の確保が通らなかった")
	}
	room.DeliverClaimed("r-1")
	room.Cancel("r-1")
	room.DeliverCancellation("r-1")
	if room.DeliverClaim("r-1") {
		t.Fatal("同じ予約の確保指示を再送すると席を取り直せた")
	}
}
