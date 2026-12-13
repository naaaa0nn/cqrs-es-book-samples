package booking

import "errors"

// ReservationID は公式 ReservationAggregateAdapter の集約識別子に当たり、予約履歴を特定する。
type ReservationID struct{ value string }

// SlotID は公式 ReservationSlotAggregateAdapter の集約識別子に当たり、枠履歴を特定する。
type SlotID struct{ value string }

// Organizer は申込の事実から一覧へ渡す主催者名。公式 ReservationRequestedEvent の参加者情報に相当する。
type Organizer struct{ name string }

// Capacity は公式 ReservationSlot の capacity に当たり、枠が守る定員を表す。
type Capacity struct{ seats int }

// Status は公式 ReservationStatus に当たり、次に受け付ける依頼を判断する段階を表す。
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

// Reservation は公式 Reservation に当たり、予約の遷移を判断し、履歴から状態を再現する集約。
type Reservation struct {
	slot    SlotID
	status  Status
	pending []reservationEvent
}

// Request は公式 Reservation.request に当たり、申込を検査して新規イベントを起こす。
func Request(id ReservationID, slot SlotID, organizer Organizer) (*Reservation, error) {
	if id.value == "" || slot.value == "" || organizer.name == "" {
		return nil, ErrInvalidRequest
	}
	booking := &Reservation{}
	booking.raise(requested{slot, organizer})
	return booking, nil
}

// Cancel は公式 Reservation.cancel に当たり、現在の段階で取消を判断して取消の事実を起こす。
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

// Approve は公式 Reservation.approve に当たり、枠確保済みの予約から承認の事実を起こす。
func (r *Reservation) Approve() error {
	if r.status != secured {
		return ErrTransition
	}
	r.raise(reservationApproved{})
	return nil
}

// Reject は公式 Reservation.reject に当たり、枠確保済みの予約から却下の事実を起こす。
func (r *Reservation) Reject() error {
	if r.status != secured {
		return ErrTransition
	}
	r.raise(reservationRejected{})
	return nil
}

// raise は公式アダプタの AggregateLifecycle.apply に当たり、新しい事実を反映して保存待ちに積む。
func (r *Reservation) raise(event reservationEvent) {
	r.apply(event)
	r.pending = append(r.pending, event)
}

// apply は公式 ReservationAggregateAdapter.on と Reservation.applyEvent に当たり、既知の事実を集約状態に写す。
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

// Rehydrate は公式 ReservationAggregateAdapter.on を通る履歴再生に当たり、保存済みの事実を順に反映する。
func Rehydrate(history []reservationEvent) *Reservation {
	booking := &Reservation{}
	for _, event := range history {
		booking.apply(event)
	}
	return booking
}
