package booking

import "errors"

// ErrInvalidSlot は公式 ReservationSlot.create と同じく、枠作成に必要な値の不備を示す。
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

// Slot は公式の通常例の ReservationSlot に当たり、定員と確保者を管理する集約。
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

// Claim は公式 ReservationSlot.claimSlot に当たり、定員と既存の確保者から確保の可否を判断する。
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

// Release は公式 ReservationSlot.releaseSlot に当たり、確保者の席を返す事実を起こす。
func (s *Slot) Release(id ReservationID) {
	if _, exists := s.holders[id]; exists {
		s.raise(slotReleased{id})
	}
}

// raise は公式枠アダプタの AggregateLifecycle.apply に当たり、新しい事実を反映して保存待ちに積む。
func (s *Slot) raise(event slotEvent) {
	s.apply(event)
	s.pending = append(s.pending, event)
}

// apply は公式 ReservationSlotAggregateAdapter.on と ReservationSlot.applyEvent に当たり、確保者と定員に事実を写す。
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

// restoreSlot は公式 ReservationSlotAggregateAdapter.on を通る履歴再生に当たり、枠を保存済みの事実から復元する。
func restoreSlot(history []slotEvent) *Slot {
	slot := &Slot{}
	for _, event := range history {
		slot.apply(event)
	}
	return slot
}
