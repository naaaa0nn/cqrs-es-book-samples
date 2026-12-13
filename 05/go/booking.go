package booking

import "errors"

type BookingID struct{ value string }

func NewBookingID(value string) (BookingID, error) {
	if value == "" {
		return BookingID{}, errors.New("予約IDが必要です")
	}
	return BookingID{value: value}, nil
}

type RequestBooking struct{ ID BookingID }
type ConfirmBooking struct{ ID BookingID }

type BookingRequested struct{ ID BookingID }
type BookingConfirmed struct{ ID BookingID }

var (
	ErrWrongBooking = errors.New("別の予約です")
	ErrNotPending   = errors.New("申込中の予約だけを確定できます")
)

type Booking struct {
	id    BookingID
	phase bookingPhase
}

type bookingPhase struct{ name string }

var (
	pending   = bookingPhase{"申込中"}
	confirmed = bookingPhase{"確定"}
)

func Request(command RequestBooking) (Booking, BookingRequested, error) {
	if command.ID == (BookingID{}) {
		return Booking{}, BookingRequested{}, ErrWrongBooking
	}
	event := BookingRequested(command)
	return Booking{id: event.ID, phase: pending}, event, nil
}

func (b *Booking) Confirm(command ConfirmBooking) (BookingConfirmed, error) {
	if command.ID != b.id {
		return BookingConfirmed{}, ErrWrongBooking
	}
	if b.phase != pending {
		return BookingConfirmed{}, ErrNotPending
	}
	b.phase = confirmed
	return BookingConfirmed{ID: b.id}, nil
}
