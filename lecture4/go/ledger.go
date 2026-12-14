package transfer

import (
	"errors"
	"sync"
)

var errConflict = errors.New("口座の版が進みました")

// ledger は一口座の開設時の事実と、その後の結果をメモリに保持します。
type ledger struct {
	mu      sync.Mutex
	id      string
	opening int64
	closed  bool
	history []result
}

// NewLedger は口座開設時の事実から台帳を作ります。
func NewLedger(id string, opening int64, closed bool) *ledger {
	return &ledger{id: id, opening: opening, closed: closed}
}

func (l *ledger) load() (account, int) {
	l.mu.Lock()
	defer l.mu.Unlock()
	return l.restore(), 1 + len(l.history)
}

// restore の呼び手は台帳のロックを保持します。
func (l *ledger) restore() account {
	a := NewAccount(l.id, l.opening, l.closed)
	for _, outcome := range l.history {
		a.apply(outcome)
	}
	return a
}

func (l *ledger) append(expectedVersion int, outcome result) error {
	l.mu.Lock()
	defer l.mu.Unlock()
	if expectedVersion != 1+len(l.history) {
		return errConflict
	}
	l.history = append(l.history, outcome)
	return nil
}

func post(l *ledger, cmd request) (result, error) {
	a, version := l.load()
	outcome, fresh, err := a.decide(cmd)
	if err != nil || !fresh {
		return outcome, err
	}
	if err := l.append(version, outcome); err != nil {
		return result{}, err
	}
	return outcome, nil
}
