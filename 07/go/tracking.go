// Package chapter07 は支払いをまたぐ追跡と、サーガによる進行を示す。
package chapter07

import "time"

type ProcessID string
type EventID string

type EventKind struct{ name string }

var (
	Accepted              = EventKind{"PaymentAccepted"}
	CreditAccepted        = EventKind{"CreditAccepted"}
	CreditRejected        = EventKind{"CreditRejected"}
	BankTransferRequested = EventKind{"BankTransferRequested"}
	Completed             = EventKind{"PaymentCompleted"}
	Notified              = EventKind{"CompletionNotified"}
)

type Method struct{ name string }

var (
	Credit = Method{"credit"}
	Bank   = Method{"bank"}
)

type Message struct {
	ID          EventID
	OccurredAt  time.Time
	AggregateID ProcessID
	Correlation ProcessID
	Payment     ProcessID
	Kind        EventKind
	Method      Method
}

type EventLog struct {
	messages []Message
}

func (l *EventLog) Append(messages ...Message) {
	l.messages = append(l.messages, messages...)
}

// ReadAggregate は集約識別子の付いたイベントだけを返す。
func (l *EventLog) ReadAggregate(id ProcessID) []Message {
	var result []Message
	for _, message := range l.messages {
		if id != "" && message.AggregateID == id {
			result = append(result, message)
		}
	}
	return result
}

// ScanProcess は全イベントを読み、相関用のメタデータで絞り込む。
func (l *EventLog) ScanProcess(id ProcessID) []Message {
	var result []Message
	for _, message := range l.messages {
		if id != "" && message.Correlation == id {
			result = append(result, message)
		}
	}
	return result
}

type Tracker struct {
	cursor int
	seen   map[EventID]struct{}
	views  map[ProcessID]TrackingView
}

type TrackingView struct {
	Status  EventKind
	History []Message
}

func NewTracker() *Tracker {
	return &Tracker{seen: make(map[EventID]struct{}), views: make(map[ProcessID]TrackingView)}
}

// CatchUp はこの投影が読んだ位置から再開する。状態は保存済みの事実だけで再構築できる。
func (t *Tracker) CatchUp(log *EventLog) {
	for _, message := range log.messages[t.cursor:] {
		t.Consume(message)
		t.cursor++
	}
}

// Consume は同じメッセージ ID の再配信を一度にまとめる。
func (t *Tracker) Consume(message Message) {
	if message.Correlation == "" {
		return
	}
	if _, seen := t.seen[message.ID]; seen {
		return
	}
	view := t.views[message.Correlation]
	switch message.Kind {
	case Accepted, CreditAccepted, CreditRejected, BankTransferRequested, Completed:
		view.Status = message.Kind
	}
	view.History = append(view.History, message)
	t.views[message.Correlation] = view
	t.seen[message.ID] = struct{}{}
}

func (t *Tracker) Get(id ProcessID) (TrackingView, bool) {
	view, ok := t.views[id]
	view.History = append([]Message(nil), view.History...)
	return view, ok
}
