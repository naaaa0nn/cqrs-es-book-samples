package transfer

import (
	"errors"
	"math"
)

var errInvalidRequest = errors.New("口座の操作を特定できません")

type account struct {
	id      string
	balance int64
	closed  bool
	results map[postingKey]result
}

type postingKey struct {
	transferID string
	action     operation
}

// NewAccount は口座開設時の残高と入金可否から判断用の状態を作ります。
func NewAccount(id string, opening int64, closed bool) account {
	return account{id: id, balance: opening, closed: closed, results: make(map[postingKey]result)}
}

// decide は同じ依頼の再試行に確定済みの結果を返し、新しい判断と区別します。
func (a account) decide(cmd request) (outcome result, fresh bool, err error) {
	if cmd.accountID != a.id || cmd.transferID == "" || cmd.amount <= 0 {
		return result{}, false, errInvalidRequest
	}
	key := postingKey{cmd.transferID, cmd.action}
	if previous, exists := a.results[key]; exists {
		if previous.request != cmd {
			return result{}, false, errInvalidRequest
		}
		return previous, false, nil
	}
	switch cmd.action {
	case debit:
		return result{cmd, !a.closed && a.balance >= cmd.amount}, true, nil
	case credit:
		return result{cmd, !a.closed && a.balance <= math.MaxInt64-cmd.amount}, true, nil
	case refund:
		debited := a.results[postingKey{cmd.transferID, debit}]
		if !debited.accepted || debited.amount != cmd.amount || a.balance > math.MaxInt64-cmd.amount {
			return result{}, false, errInvalidRequest
		}
		return result{cmd, true}, true, nil
	default:
		return result{}, false, errInvalidRequest
	}
}

func (a *account) apply(outcome result) {
	a.results[postingKey{outcome.transferID, outcome.action}] = outcome
	if !outcome.accepted {
		return
	}
	if outcome.action == debit {
		a.balance -= outcome.amount
		return
	}
	a.balance += outcome.amount
}
