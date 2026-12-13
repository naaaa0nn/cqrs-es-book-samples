// Package chapter06 は支払いの受付、外部結果、完了、結果照会を分けて扱う。
package chapter06

import (
	"context"
	"errors"
	"fmt"
	"slices"
)

// ProcessID は支払いの事実と照会を結び付ける識別子。公式の PaymentProcessId に対応する。
type ProcessID string

// AccountID は支払いを依頼する口座の識別子。公式の AccountId に対応する。
type AccountID string

// Yen は外部へ依頼する円単位の金額。公式の StartPaymentCommand.amount に対応する。
type Yen int64

// TransferReference は着金を振込依頼と照合する受付番号。公式の BankTransferRequestedEvent が保持する transferId に対応する。
type TransferReference string

// Method は受付後の支払い経路を決める値。公式の PaymentMethod に対応する。
type Method struct{ name string }

// CreditDecision は API の正常応答に含まれる業務上の決済結果。公式の CreditMakePaymentResponse.accepted に対応する。
type CreditDecision struct{ name string }

var (
	Credit = Method{"credit"}
	Bank   = Method{"bank"}

	Approved = CreditDecision{"approved"}
	Declined = CreditDecision{"declined"}
)

// Request は支払いの受付と手段別の外部依頼に必要な値。公式の StartPaymentCommand に対応する。
type Request struct {
	ID      ProcessID
	Account AccountID
	Amount  Yen
	Method  Method
}

// EventKind は支払いの判断、外部結果、通知を識別する。
// 公式で PaymentProcessEvent と外部サービスの個別のイベント型が担う区別を表す。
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

// Event は支払い ID と、記録の種類に必要な値を持つ。
// 公式の PaymentProcessAcceptedEvent、CreditMakePaymentFailedEvent、BankTransferRequestedEvent などを一つの型にまとめる。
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

// process は完了の判断に必要な状態を持つ支払い集約。公式の PaymentProcess に対応する。
type process struct {
	id        ProcessID
	completed bool
}

// apply は受付と完了の事実だけを集約状態へ写し、外部結果や通知で状態を変えない。公式の PaymentProcess.applyEvent に対応する。
func (p *process) apply(event Event) {
	switch event.Kind {
	case PaymentAccepted:
		p.id = event.ID
	case PaymentCompleted:
		p.completed = true
	}
}

// complete は完了できる状態かを判定して完了の事実を作り、反映する。公式の PaymentProcess.complete と PaymentProcessAggregateAdapter.handle に対応する。
func (p *process) complete() (Event, error) {
	if p.id == "" || p.completed {
		return Event{}, ErrInvalidStep
	}
	event := Event{ID: p.id, Kind: PaymentCompleted}
	p.apply(event)
	return event, nil
}

// Workflow は支払いの受付から通知までを一手ずつ進め、集約と外部サービスの事実を同じメモリに保持する。
// 公式の PaymentProcessAggregateAdapter と、手段別・完了・通知のハンドラを組み合わせた模型。
type Workflow struct {
	credit  CreditAPI
	bank    BankAPI
	notify  func(context.Context, ProcessID) error
	streams map[ProcessID][]Event
	log     []Event
}

// NewWorkflow は公式の CreditService、BankTransferService、NotificationService に対応する外部処理を差し替えられる支払いフローを作る。
func NewWorkflow(credit CreditAPI, bank BankAPI, notify func(context.Context, ProcessID) error) *Workflow {
	return &Workflow{credit: credit, bank: bank, notify: notify, streams: make(map[ProcessID][]Event)}
}

// Start は入力を受け付けて進行の起点を保存する。公式の PaymentProcess.create と PaymentProcessAggregateAdapter の開始コマンド処理に対応する。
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

// Advance は直前の事実から外部呼び出し、完了、通知のいずれかを一手だけ実行する。
// 公式の PaymentProcessCreditPaymentHandler.on や PaymentProcessCompleteHandler.on、PaymentProcessNotificationHandler.on に対応する。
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

// execute は外部 API の成立・拒否・呼び出し失敗を後続処理が区別できる事実に変える。公式の CreditService.handle と BankTransferService.handle に対応する。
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

// DetectTransfer は依頼の受付番号と一致する着金だけを記録する。公式の BankTransferCompleteHandler.on が受け取る BankTransferDetectedEvent に対応する。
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

// record は同じ事実を支払いごとの列と、投影が全支払いを読む順番の列に追記する。
// PaymentProcessAggregateAdapter の apply とサービスの EventGateway.publish が生む事実を模型では同じ場所へ置く。
func (w *Workflow) record(event Event) {
	w.streams[event.ID] = append(w.streams[event.ID], event)
	w.log = append(w.log, event)
}

// Events は支払いの事実を保存順に返す。公式の PaymentProcessAggregateAdapter と CreditService などが別々に発行する事実を一つの列として検査できる。
func (w *Workflow) Events(id ProcessID) []Event {
	return slices.Clone(w.streams[id])
}
