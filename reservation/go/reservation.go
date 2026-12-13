package booking

import "errors"

type ReservationID struct{ value string }
type SlotID struct{ value string }
type Organizer struct{ name string }
type Capacity struct{ seats int }

type Status struct{ name string }

var (
	tentative = Status{"仮予約"}
	secured   = Status{"枠確保済み"}
	approved  = Status{"承認済み"}
	cancelled = Status{"取消済み"}
	rejected  = Status{"却下済み"}
	failed    = Status{"枠確保失敗"}
)

var (
	ErrInvalidRequest   = errors.New("予約ID、枠ID、主催者名が必要です")
	ErrAlreadyCancelled = errors.New("予約は取消済みです")
	ErrTransition       = errors.New("この状態では実行できません")
	ErrNotFound         = errors.New("集約が存在しません")
)

type reservationEvent interface{ reservationFact() }

type requested struct {
	slot      SlotID
	organizer Organizer
}

type slotAccepted struct{}
type slotUnavailable struct{}
type reservationApproved struct{}
type reservationCancelled struct{}
type reservationRejected struct{}

func (requested) reservationFact()            {}
func (slotAccepted) reservationFact()         {}
func (slotUnavailable) reservationFact()      {}
func (reservationApproved) reservationFact()  {}
func (reservationCancelled) reservationFact() {}
func (reservationRejected) reservationFact()  {}

type Reservation struct {
	slot    SlotID
	status  Status
	pending []reservationEvent
}

func Request(id ReservationID, slot SlotID, organizer Organizer) (*Reservation, error) {
	if id.value == "" || slot.value == "" || organizer.name == "" {
		return nil, ErrInvalidRequest
	}
	booking := &Reservation{}
	booking.raise(requested{slot, organizer})
	return booking, nil
}

func (r *Reservation) Cancel() error {
	switch r.status {
	case cancelled:
		return ErrAlreadyCancelled
	case tentative, secured, approved:
		r.raise(reservationCancelled{})
		return nil
	default:
		return ErrTransition
	}
}

func (r *Reservation) Approve() error {
	if r.status != secured {
		return ErrTransition
	}
	r.raise(reservationApproved{})
	return nil
}

func (r *Reservation) Reject() error {
	if r.status != secured {
		return ErrTransition
	}
	r.raise(reservationRejected{})
	return nil
}

func (r *Reservation) raise(event reservationEvent) {
	r.apply(event)
	r.pending = append(r.pending, event)
}

func (r *Reservation) apply(event reservationEvent) {
	switch fact := event.(type) {
	case requested:
		r.slot, r.status = fact.slot, tentative
	case slotAccepted:
		r.status = secured
	case slotUnavailable:
		r.status = failed
	case reservationApproved:
		r.status = approved
	case reservationCancelled:
		r.status = cancelled
	case reservationRejected:
		r.status = rejected
	}
}

// Rehydrate は保存済みイベントを順に反映し、未保存イベントを積まない。
func Rehydrate(history []reservationEvent) *Reservation {
	booking := &Reservation{}
	for _, event := range history {
		booking.apply(event)
	}
	return booking
}
