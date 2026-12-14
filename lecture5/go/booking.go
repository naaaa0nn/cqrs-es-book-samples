package booking

import "errors"

type kind string

const (
	requested kind = "仮予約を作成した"
	claimed   kind = "席を確保した"
	full      kind = "満席で確保できなかった"
	accepted  kind = "枠確保済みになった"
	failed    kind = "申込が不成立になった"
	approved  kind = "予約を承認した"
	cancelled kind = "予約を取り消した"
	released  kind = "席を解放した"
)

type fact struct {
	kind
	bookingID string
	slotID    string
}

type action uint8

const (
	claim action = iota + 1
	recordClaim
	recordFailure
	approve
	cancel
	release
)

type command struct {
	action
	bookingID string
	slotID    string
}

var errNotAllowed = errors.New("現在の状態では依頼を成立させられません")

type booking struct {
	id, slotID string
	status     kind
}

// NewBooking は申込から仮予約と、その成立を伝える事実を作ります。
func NewBooking(bookingID, slotID string) (booking, fact, error) {
	if bookingID == "" || slotID == "" {
		return booking{}, fact{}, errNotAllowed
	}
	event := fact{requested, bookingID, slotID}
	var reservation booking
	reservation.apply(event)
	return reservation, event, nil
}

func (b booking) decide(cmd command) (fact, error) {
	if cmd.bookingID != b.id || cmd.slotID != b.slotID {
		return fact{}, errNotAllowed
	}
	switch {
	case cmd.action == recordClaim && b.status == requested:
		return fact{accepted, b.id, b.slotID}, nil
	case cmd.action == recordFailure && b.status == requested:
		return fact{failed, b.id, b.slotID}, nil
	case cmd.action == approve && b.status == accepted:
		return fact{approved, b.id, b.slotID}, nil
	case cmd.action == cancel && b.status == approved:
		return fact{cancelled, b.id, b.slotID}, nil
	default:
		return fact{}, errNotAllowed
	}
}

func (b *booking) apply(event fact) {
	*b = booking{event.bookingID, event.slotID, event.kind}
}

// slot は一件の予約だけが確保できる時間枠です。
type slot struct {
	id    string
	owner string
}

// NewSlot はまだ誰にも確保されていない枠を作ります。
func NewSlot(id string) slot {
	return slot{id: id}
}

func (s slot) decide(cmd command) (fact, error) {
	if cmd.slotID != s.id || cmd.bookingID == "" {
		return fact{}, errNotAllowed
	}
	switch {
	case cmd.action == claim && s.owner == "":
		return fact{claimed, cmd.bookingID, s.id}, nil
	case cmd.action == claim && s.owner != cmd.bookingID:
		return fact{full, cmd.bookingID, s.id}, nil
	case cmd.action == release && s.owner == cmd.bookingID:
		return fact{released, cmd.bookingID, s.id}, nil
	default:
		return fact{}, errNotAllowed
	}
}

func (s *slot) apply(event fact) {
	switch event.kind {
	case claimed:
		s.owner = event.bookingID
	case released:
		s.owner = ""
	}
}
