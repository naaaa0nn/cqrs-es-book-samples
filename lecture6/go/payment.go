package payment

import (
	"context"
	"errors"
	"sync"
)

type paymentID string
type yen int64

type chargeRequest struct {
	id     paymentID
	amount yen
}

type chargeOutcome uint8

const (
	approved chargeOutcome = iota + 1
	declined
)

type status uint8

const (
	awaitingResult status = iota
	paid
	rejected
)

var (
	errInvalidPayment    = errors.New("支払い ID と正の金額が必要です")
	errDifferentPayment  = errors.New("同じ支払い ID に異なる金額が指定されました")
	errUnknownPayment    = errors.New("支払いの受付がありません")
	errUnknownOutcome    = errors.New("決済会社の確定結果を解釈できません")
	errConflictingResult = errors.New("保存済みの決済結果と矛盾しています")
)

func decideResult(current status, outcome chargeOutcome) (status, error) {
	var next status
	switch outcome {
	case approved:
		next = paid
	case declined:
		next = rejected
	default:
		return current, errUnknownOutcome
	}
	if current != awaitingResult && current != next {
		return current, errConflictingResult
	}
	return next, nil
}

type payment struct {
	request chargeRequest
	status  status
}

// charge は同じ支払い ID と金額に対して一度だけ決済し、再試行には同じ確定結果を返す。
type charge func(context.Context, chargeRequest) (chargeOutcome, error)

type payments struct {
	mu       sync.Mutex
	accepted map[paymentID]payment
	charge   charge
}

// NewPayments は決済先への請求手段を受け取り、支払いの受付を始める。
func NewPayments(provider charge) *payments {
	return &payments{accepted: make(map[paymentID]payment), charge: provider}
}

func (p *payments) accept(request chargeRequest) error {
	if request.id == "" || request.amount <= 0 {
		return errInvalidPayment
	}
	p.mu.Lock()
	defer p.mu.Unlock()

	if saved, ok := p.accepted[request.id]; ok {
		if saved.request != request {
			return errDifferentPayment
		}
		return nil
	}
	p.accepted[request.id] = payment{request: request, status: awaitingResult}
	return nil
}

func (p *payments) attempt(ctx context.Context, id paymentID) error {
	p.mu.Lock()
	saved, exists := p.accepted[id]
	p.mu.Unlock()

	if !exists {
		return errUnknownPayment
	}
	if saved.status != awaitingResult {
		return nil
	}

	outcome, err := p.charge(ctx, saved.request)
	if err != nil {
		return err
	}

	p.mu.Lock()
	defer p.mu.Unlock()

	current := p.accepted[id]
	next, err := decideResult(current.status, outcome)
	if err != nil {
		return err
	}
	current.status = next
	p.accepted[id] = current
	return nil
}

func (p *payments) query(id paymentID) (status, bool) {
	p.mu.Lock()
	defer p.mu.Unlock()

	saved, exists := p.accepted[id]
	return saved.status, exists
}
