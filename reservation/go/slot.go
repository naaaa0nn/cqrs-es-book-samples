package booking

import "errors"

var ErrInvalidSlot = errors.New("枠IDと正の定員が必要です")

type slotEvent interface{ slotFact() }
type slotCreated struct{ capacity Capacity }
type slotClaimed struct{ reservation ReservationID }
type claimFailed struct{ reservation ReservationID }
type slotReleased struct{ reservation ReservationID }

func (slotCreated) slotFact()  {}
func (slotClaimed) slotFact()  {}
func (claimFailed) slotFact()  {}
func (slotReleased) slotFact() {}

type Slot struct {
	capacity Capacity
	holders  map[ReservationID]struct{}
	pending  []slotEvent
}

type claimOutcome struct{ name string }

var (
	claimed = claimOutcome{"確保"}
	full    = claimOutcome{"満席"}
)

func (s *Slot) Claim(id ReservationID) claimOutcome {
	if _, exists := s.holders[id]; exists {
		return claimed
	}
	if len(s.holders) == s.capacity.seats {
		s.raise(claimFailed{id})
		return full
	}
	s.raise(slotClaimed{id})
	return claimed
}

func (s *Slot) Release(id ReservationID) {
	if _, exists := s.holders[id]; exists {
		s.raise(slotReleased{id})
	}
}

func (s *Slot) raise(event slotEvent) {
	s.apply(event)
	s.pending = append(s.pending, event)
}

func (s *Slot) apply(event slotEvent) {
	switch fact := event.(type) {
	case slotCreated:
		s.capacity = fact.capacity
		s.holders = make(map[ReservationID]struct{})
	case slotClaimed:
		s.holders[fact.reservation] = struct{}{}
	case slotReleased:
		delete(s.holders, fact.reservation)
	case claimFailed:
		// 満席という結果を記録しても、確保者は変わらない。
	}
}

func restoreSlot(history []slotEvent) *Slot {
	slot := &Slot{}
	for _, event := range history {
		slot.apply(event)
	}
	return slot
}
