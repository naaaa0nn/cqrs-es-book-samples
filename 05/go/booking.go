package booking

import "errors"

// BookingID は申込と確定の対象を同じ予約に結びつける識別子。第5章の独自例。
type BookingID struct{ value string }

// NewBookingID は対象のない予約コマンドを作らないために、識別子を検査する。
func NewBookingID(value string) (BookingID, error) {
	if value == "" {
		return BookingID{}, errors.New("予約IDが必要です")
	}
	return BookingID{value: value}, nil
}

// RequestBooking は予約の受付を求めるコマンド。第5章の独自例。
type RequestBooking struct{ ID BookingID }

// ConfirmBooking は受付済みの予約を確定するコマンド。第5章の独自例。
type ConfirmBooking struct{ ID BookingID }

// BookingRequested は申込が受理された事実。第5章の独自例。
type BookingRequested struct{ ID BookingID }

// BookingConfirmed は予約が確定した事実。第5章の独自例。
type BookingConfirmed struct{ ID BookingID }

var (
	ErrWrongBooking = errors.New("別の予約です")
	ErrNotPending   = errors.New("申込中の予約だけを確定できます")
)

// Booking は同じ予約を二度確定しない規則を守る集約。第5章の独自例。
type Booking struct {
	id    BookingID
	phase bookingPhase
}

type bookingPhase struct{ name string }

var (
	pending   = bookingPhase{"申込中"}
	confirmed = bookingPhase{"確定"}
)

// Request は申込を検査し、予約集約と受付の事実を作る。
func Request(command RequestBooking) (Booking, BookingRequested, error) {
	if command.ID == (BookingID{}) {
		return Booking{}, BookingRequested{}, ErrWrongBooking
	}
	event := BookingRequested(command)
	return Booking{id: event.ID, phase: pending}, event, nil
}

// Confirm は対象IDと受付済みの段階を確かめ、確定の事実を返す。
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
