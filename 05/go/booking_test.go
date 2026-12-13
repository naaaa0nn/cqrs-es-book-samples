package booking

import (
	"errors"
	"testing"
)

// TestConfirmRequiresPendingBooking は対象違いと二重確定が新しい事実を生まないことを確かめる。
func TestConfirmRequiresPendingBooking(t *testing.T) {
	id, err := NewBookingID("r-1")
	if err != nil {
		t.Fatal(err)
	}
	booking, requested, err := Request(RequestBooking{ID: id})
	if err != nil || requested.ID != id {
		t.Fatalf("申込結果 = %+v, %v", requested, err)
	}

	other, err := NewBookingID("r-2")
	if err != nil {
		t.Fatal(err)
	}
	if _, err := booking.Confirm(ConfirmBooking{ID: other}); !errors.Is(err, ErrWrongBooking) {
		t.Fatalf("別の予約への指示 = %v", err)
	}
	event, err := booking.Confirm(ConfirmBooking{ID: id})
	if err != nil || event.ID != id {
		t.Fatalf("確定結果 = %+v, %v", event, err)
	}
	event, err = booking.Confirm(ConfirmBooking{ID: id})
	if event != (BookingConfirmed{}) || !errors.Is(err, ErrNotPending) {
		t.Fatalf("二重確定 = %+v, %v", event, err)
	}
}
