package booking

import (
	"errors"
	"testing"
)

func decision(t *testing.T, decide func(command) (fact, error), cmd command, want kind) fact {
	t.Helper()
	event, err := decide(cmd)
	if err != nil || event != (fact{want, cmd.bookingID, cmd.slotID}) {
		t.Fatalf("判断 = %+v、err = %v、期待する出来事 = %s", event, err, want)
	}
	return event
}

func next(t *testing.T, event fact) command {
	t.Helper()
	cmd, ok := follow(event)
	if !ok {
		t.Fatalf("次の依頼を作れません: %+v", event)
	}
	return cmd
}

// TestOneRoom は二件の申込から承認と取消後の席の解放までを追います。
func TestOneRoom(t *testing.T) {
	const slotID = "room-a/10:00"
	room := NewSlot(slotID)
	display := NewView()
	first, firstRequested, err := NewBooking("r-1", slotID)
	if err != nil {
		t.Fatal(err)
	}
	display.apply(firstRequested)
	second, secondRequested, err := NewBooking("r-2", slotID)
	if err != nil {
		t.Fatal(err)
	}
	display.apply(secondRequested)
	approveFirst := command{approve, "r-1", slotID}
	if event, err := first.decide(approveFirst); !errors.Is(err, errNotAllowed) || event != (fact{}) {
		t.Fatalf("確保前の承認 = %+v、err = %v", event, err)
	}

	won := decision(t, room.decide, next(t, firstRequested), claimed)
	room.apply(won)
	// 表示は確保の反映前なので、まだ空きがあります。
	if display.remaining != 1 || display.bookings["r-2"] != "仮予約" {
		t.Fatalf("枠確保を反映する前の表示 = %+v", display)
	}
	lost := decision(t, room.decide, next(t, secondRequested), full)
	if event, err := second.decide(command{approve, "r-2", slotID}); !errors.Is(err, errNotAllowed) || event != (fact{}) {
		t.Fatalf("満席の結果が届く前の承認 = %+v、エラー = %v", event, err)
	}
	notBooked := decision(t, second.decide, next(t, lost), failed)
	second.apply(notBooked)
	display.apply(notBooked)

	display.apply(won)
	secured := decision(t, first.decide, next(t, won), accepted)
	first.apply(secured)
	display.apply(secured)
	confirmation := decision(t, first.decide, approveFirst, approved)
	first.apply(confirmation)
	display.apply(confirmation)
	if event, err := first.decide(approveFirst); !errors.Is(err, errNotAllowed) || event != (fact{}) {
		t.Fatalf("二度目の承認 = %+v、err = %v", event, err)
	}

	cancellation := decision(t, first.decide, command{cancel, "r-1", slotID}, cancelled)
	first.apply(cancellation)
	display.apply(cancellation)
	if display.bookings["r-1"] != "取消済み" || display.bookings["r-2"] != "不成立" || display.remaining != 0 {
		t.Fatalf("取消反映後 = %+v", display)
	}
	if event, err := room.decide(command{release, "r-2", slotID}); !errors.Is(err, errNotAllowed) || event != (fact{}) {
		t.Fatalf("確保者以外の解放 = %+v、err = %v", event, err)
	}
	releaseFact := decision(t, room.decide, next(t, cancellation), released)
	room.apply(releaseFact)
	display.apply(releaseFact)
	if room.owner != "" || display.remaining != 1 || display.bookings["r-1"] != "取消済み" {
		t.Fatalf("解放後の枠 = %+v、表示 = %+v", room, display)
	}
}
