package checkout

import (
	"errors"
	"slices"
	"sync"
)

var (
	errInvalidFact   = errors.New("受信した支払いの事実に必要な識別子がありません")
	errMessageReused = errors.New("同じメッセージ ID に別の事実が記録されています")
)

type journal struct {
	mu     sync.Mutex
	sagas  map[paymentID]saga
	seen   map[messageID]fact
	facts  []fact
	outbox map[commandKey]command
}

// NewJournal は支払いごとの進行、受信した事実、送信待ちの依頼を記録する場所を作る。
func NewJournal() *journal {
	return &journal{
		sagas:  make(map[paymentID]saga),
		seen:   make(map[messageID]fact),
		outbox: make(map[commandKey]command),
	}
}

func (j *journal) receive(event fact) error {
	if event.id == "" || event.payment == "" {
		return errInvalidFact
	}
	switch event.kind {
	case checkoutStarted:
		if event.authorization == "" || event.reservation == "" {
			return errInvalidFact
		}
	case cardDeclined:
		if event.authorization == "" {
			return errInvalidFact
		}
	case reservationReleased:
		if event.reservation == "" {
			return errInvalidFact
		}
	default:
		return errInvalidFact
	}

	j.mu.Lock()
	defer j.mu.Unlock()

	if saved, exists := j.seen[event.id]; exists {
		if saved != event {
			return errMessageReused
		}
		return nil
	}

	current := j.sagas[event.payment]
	next, outgoing := current.decide(event)
	if next != current {
		j.sagas[event.payment] = next
	}
	if outgoing != nil {
		j.outbox[outgoing.key] = *outgoing
	}
	j.seen[event.id] = event
	j.facts = append(j.facts, event)
	return nil
}

func (j *journal) history() []fact {
	j.mu.Lock()
	defer j.mu.Unlock()

	return slices.Clone(j.facts)
}

// trace 経由で読み直すときは事実を選ぶだけで、進行や送信待ちを書き換えない。
func trace(history []fact, payment paymentID) []fact {
	var selected []fact
	for _, event := range history {
		if event.payment == payment {
			selected = append(selected, event)
		}
	}
	return selected
}
