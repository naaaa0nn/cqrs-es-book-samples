// Package chapter07 は支払いごとに発信元をまたぐ追跡と、サーガによる進行を示す。
package chapter07

import "time"

// ProcessID は支払いを識別する値。公式の PaymentProcessId と、メタデータの processId に格納する値に対応する。
type ProcessID string

// EventID は個々のメッセージを識別する値。公式の PaymentProcessTrackingProjection が読む EventMessage.getIdentifier に対応する。
type EventID string

// EventKind は進行表示と履歴に使う事実の種類。公式の PaymentProcessTrackingProjection.deriveStatus が区別するイベント型に対応する。
type EventKind struct{ name string }

var (
	Accepted              = EventKind{"PaymentAccepted"}
	CreditAccepted        = EventKind{"CreditAccepted"}
	CreditRejected        = EventKind{"CreditRejected"}
	BankTransferRequested = EventKind{"BankTransferRequested"}
	Completed             = EventKind{"PaymentCompleted"}
	Notified              = EventKind{"CompletionNotified"}
)

// Method は外部処理を選ぶための手段。公式の PaymentMethod に対応する。
type Method struct{ name string }

var (
	Credit = Method{"credit"}
	Bank   = Method{"bank"}
)

// Message は事実のペイロードと配送時の付帯情報を表す。公式の EventMessage に対応し、集約 ID と相関 ID を別に持つ。
type Message struct {
	ID          EventID
	OccurredAt  time.Time
	AggregateID ProcessID
	Correlation ProcessID
	Payment     ProcessID
	Kind        EventKind
	Method      Method
}

// EventLog は集約が出した事実と集約外の事実を保持する。公式の PaymentProcessEventStoreQuery が参照する EventStore の模型。
type EventLog struct {
	messages []Message
}

// Append は発生した事実を受け取った順に追記する。公式の PaymentProcessEventStoreQuery が読む保存済みイベント列を用意する。
func (l *EventLog) Append(messages ...Message) {
	l.messages = append(l.messages, messages...)
}

// ReadAggregate は集約識別子の付いたイベントだけを返す。公式の PaymentProcessEventStoreQuery.getEventsForAggregate に対応する。
func (l *EventLog) ReadAggregate(id ProcessID) []Message {
	var result []Message
	for _, message := range l.messages {
		if id != "" && message.AggregateID == id {
			result = append(result, message)
		}
	}
	return result
}

// ScanProcess は全イベントを読み、相関用のメタデータで絞り込む。公式の PaymentProcessEventStoreQuery.getEventsWithMetadata に対応する。
func (l *EventLog) ScanProcess(id ProcessID) []Message {
	var result []Message
	for _, message := range l.messages {
		if id != "" && message.Correlation == id {
			result = append(result, message)
		}
	}
	return result
}

// Tracker は処理位置、支払いの現在表示と履歴、処理済みメッセージの識別子を持つ。
// 公式の PaymentProcessTrackingProjection と PaymentProcessTracker を組み合わせた模型。
type Tracker struct {
	cursor int
	seen   map[EventID]struct{}
	views  map[ProcessID]TrackingView
}

// TrackingView は相関 ID ごとの照会用の現在表示と発生履歴。公式の PaymentProcessTracker に対応する。
type TrackingView struct {
	Status  EventKind
	History []Message
}

// NewTracker は PaymentProcessTrackingProjection に対応する空の追跡投影を、ログの先頭から読める状態で作る。
func NewTracker() *Tracker {
	return &Tracker{seen: make(map[EventID]struct{}), views: make(map[ProcessID]TrackingView)}
}

// CatchUp はこの投影が読んだ位置から再開する。状態は保存済みの事実だけで再構築できる。
// 公式の PaymentProcessTrackingProjection へのイベント配送を、処理位置を進めて模す。
func (t *Tracker) CatchUp(log *EventLog) {
	for _, message := range log.messages[t.cursor:] {
		t.Consume(message)
		t.cursor++
	}
}

// Consume は同じメッセージ ID の再配信を一件として扱い、相関 ID ごとの照会値を更新する。
// 公式の PaymentProcessTrackingProjection.onPaymentEvent に対応する。再配信の除外は独自例。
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

// Get は追跡済みの現在表示と履歴を返す。公式の PaymentProcessTrackerRepository.findById が読む内容に対応する。
func (t *Tracker) Get(id ProcessID) (TrackingView, bool) {
	view, ok := t.views[id]
	view.History = append([]Message(nil), view.History...)
	return view, ok
}
