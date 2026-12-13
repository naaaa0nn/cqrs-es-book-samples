// Package chapter06 は支払いの受付、外部結果、完了、結果照会を分けて扱う。
package chapter06

import (
	"context"
	"errors"
	"fmt"
	"slices"
)

type ProcessID string
type AccountID string
type Yen int64
type TransferReference string
type Method struct{ name string }
type CreditDecision struct{ name string }

var (
	Credit = Method{"credit"}
	Bank   = Method{"bank"}

	Approved = CreditDecision{"approved"}
	Declined = CreditDecision{"declined"}
)

type Request struct {
	ID      ProcessID
	Account AccountID
	Amount  Yen
	Method  Method
}

type EventKind struct{ name string }

var (
	PaymentAccepted      = EventKind{"PaymentAccepted"}
	CreditAccepted       = EventKind{"CreditAccepted"}
	CreditRejected       = EventKind{"CreditRejected"}
	CreditCallFailed     = EventKind{"CreditCallFailed"}
	BankTransferAsked    = EventKind{"BankTransferAsked"}
	BankTransferFailed   = EventKind{"BankTransferFailed"}
	BankTransferDetected = EventKind{"BankTransferDetected"}
	PaymentCompleted     = EventKind{"PaymentCompleted"}
	CompletionNotified   = EventKind{"CompletionNotified"}
)

type Event struct {
	ID        ProcessID
	Kind      EventKind
	Request   Request
	Reference TransferReference
	Reason    string
}

var (
	ErrUnknownProcess = errors.New("支払い受付が見つからない")
	ErrInvalidStep    = errors.New("今の段階では実行できない")
)

// process は支払い集約の判断に必要な状態を持つ。
type process struct {
	id        ProcessID
	completed bool
}

func (p *process) apply(event Event) {
	switch event.Kind {
	case PaymentAccepted:
		p.id = event.ID
	case PaymentCompleted:
		p.completed = true
	}
}

func (p *process) complete() (Event, error) {
	if p.id == "" || p.completed {
		return Event{}, ErrInvalidStep
	}
	event := Event{ID: p.id, Kind: PaymentCompleted}
	p.apply(event)
	return event, nil
}

// Workflow は支払いの事実と外部結果の両方を記録する単一ワーカーの模型。
type Workflow struct {
	credit  CreditAPI
	bank    BankAPI
	notify  func(context.Context, ProcessID) error
	streams map[ProcessID][]Event
	log     []Event
}

func NewWorkflow(credit CreditAPI, bank BankAPI, notify func(context.Context, ProcessID) error) *Workflow {
	return &Workflow{credit: credit, bank: bank, notify: notify, streams: make(map[ProcessID][]Event)}
}

func (w *Workflow) Start(request Request) error {
	if request.ID == "" || request.Account == "" || request.Amount <= 0 {
		return errors.New("支払い ID、口座 ID、正の金額が必要")
	}
	if request.Method != Credit && request.Method != Bank {
		return errors.New("未知の支払い手段")
	}
	if _, exists := w.streams[request.ID]; exists {
		return errors.New("支払いは受付済み")
	}
	w.record(Event{ID: request.ID, Kind: PaymentAccepted, Request: request})
	return nil
}

// Advance は直前の事実から外部呼び出し、完了、通知のいずれか一手を実行する。
func (w *Workflow) Advance(ctx context.Context, id ProcessID) error {
	events := w.streams[id]
	if len(events) == 0 {
		return ErrUnknownProcess
	}
	last := events[len(events)-1]
	switch last.Kind {
	case PaymentAccepted:
		w.record(w.execute(ctx, last.Request))
	case CreditAccepted, BankTransferDetected:
		var p process
		for _, event := range events {
			p.apply(event)
		}
		event, err := p.complete()
		if err != nil {
			return err
		}
		w.record(event)
	case PaymentCompleted:
		if err := w.notify(ctx, id); err != nil {
			return fmt.Errorf("完了通知: %w", err)
		}
		w.record(Event{ID: id, Kind: CompletionNotified})
	default:
		return ErrInvalidStep
	}
	return nil
}

func (w *Workflow) execute(ctx context.Context, request Request) Event {
	result := Event{ID: request.ID}
	if request.Method == Credit {
		decision, err := w.credit.Charge(ctx, request)
		switch {
		case err != nil:
			result.Kind, result.Reason = CreditCallFailed, err.Error()
		case decision == Approved:
			result.Kind = CreditAccepted
		case decision == Declined:
			result.Kind = CreditRejected
		default:
			result.Kind, result.Reason = CreditCallFailed, "未知の決済応答"
		}
		return result
	}

	reference, err := w.bank.RequestTransfer(ctx, request)
	switch {
	case err != nil:
		result.Kind, result.Reason = BankTransferFailed, err.Error()
	case reference == "":
		result.Kind, result.Reason = BankTransferFailed, "受付番号がない"
	default:
		result.Kind, result.Reference = BankTransferAsked, reference
	}
	return result
}

func (w *Workflow) DetectTransfer(id ProcessID, reference TransferReference) error {
	events := w.streams[id]
	if len(events) == 0 {
		return ErrUnknownProcess
	}
	last := events[len(events)-1]
	if last.Kind != BankTransferAsked || reference != last.Reference {
		return ErrInvalidStep
	}
	w.record(Event{ID: id, Kind: BankTransferDetected, Reference: reference})
	return nil
}

func (w *Workflow) record(event Event) {
	w.streams[event.ID] = append(w.streams[event.ID], event)
	w.log = append(w.log, event)
}

func (w *Workflow) Events(id ProcessID) []Event {
	return slices.Clone(w.streams[id])
}
