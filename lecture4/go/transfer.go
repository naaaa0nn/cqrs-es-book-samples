package transfer

type operation uint8

const (
	debit operation = iota + 1
	credit
	refund
)

type request struct {
	transferID string
	accountID  string
	action     operation
	amount     int64
}

type result struct {
	request
	accepted bool
}

type phase uint8

const (
	awaitingDebit phase = iota
	awaitingCredit
	awaitingRefund
	completed
	failed
)

type transfer struct {
	id, source, target string
	amount             int64
	phase              phase
}

// NewTransfer は送金を引き落とし待ちとして組み立てます。
func NewTransfer(id, source, target string, amount int64) transfer {
	return transfer{id: id, source: source, target: target, amount: amount, phase: awaitingDebit}
}

func (t transfer) next() (request, bool) {
	switch t.phase {
	case awaitingDebit:
		return request{t.id, t.source, debit, t.amount}, true
	case awaitingCredit:
		return request{t.id, t.target, credit, t.amount}, true
	case awaitingRefund:
		return request{t.id, t.source, refund, t.amount}, true
	default:
		return request{}, false
	}
}

func (t transfer) advance(outcome result) transfer {
	expected, waiting := t.next()
	if !waiting || outcome.request != expected {
		return t
	}
	switch t.phase {
	case awaitingDebit:
		t.phase = failed
		if outcome.accepted {
			t.phase = awaitingCredit
		}
	case awaitingCredit:
		t.phase = awaitingRefund
		if outcome.accepted {
			t.phase = completed
		}
	case awaitingRefund:
		if outcome.accepted {
			t.phase = failed
		}
	}
	return t
}
