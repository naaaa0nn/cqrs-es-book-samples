package order

import (
	"errors"
	"time"
)

// OrderID は公式 OrderProcessSaga の関連値 orderId に当たり、結果を注文と結びつける。
type OrderID struct{ value string }

// Amount は公式 OrderCreatedEvent から決済コマンドと投影へ渡す注文金額。
type Amount struct{ yen int }

// Deadline は支払待ちを打ち切る時刻。公式の EventScheduler に予約する時点に当たる。
type Deadline struct{ at time.Time }

// OrderCreated は公式 OrderCreatedEvent に当たり、サーガの開始とサマリの作成を起こす。
type OrderCreated struct {
	ID     OrderID
	Amount Amount
}

// PaymentCompleted は公式 PaymentCompletedEvent に当たり、出荷指示と支払済み表示を起こす。
type PaymentCompleted struct{ ID OrderID }

// PaymentFailed は公式 PaymentFailedEvent に当たり、在庫解放と失敗通知を起こす。
type PaymentFailed struct{ ID OrderID }

// OrderShipped は公式 OrderShippedEvent に当たり、サーガの終了と出荷済み表示を起こす。
type OrderShipped struct{ ID OrderID }

// CancelOrder は公式 CancelOrderCommand に当たる、支払期限切れの取消指示。
type CancelOrder struct{ ID OrderID }

// ReleaseInventory は公式 ReleaseInventoryCommand に当たる、確保した在庫を戻す補償指示。
type ReleaseInventory struct{ ID OrderID }

// NotifyCustomerOfFailure は公式 NotifyCustomerOfFailureCommand に当たる、決済失敗の通知指示。
type NotifyCustomerOfFailure struct{ ID OrderID }

// ShipOrder は公式 ShipOrderCommand に当たる、支払完了後の出荷指示。
type ShipOrder struct{ ID OrderID }

// ProcessPayment は公式 ProcessPaymentCommand に当たり、注文IDと金額を決済側に渡す。
type ProcessPayment struct {
	ID     OrderID
	Amount Amount
}

// Command は公式 OrderProcessSaga が CommandGateway に渡す後続指示を表す。
type Command interface{ command() }

func (ProcessPayment) command()          {}
func (CancelOrder) command()             {}
func (ReleaseInventory) command()        {}
func (NotifyCustomerOfFailure) command() {}
func (ShipOrder) command()               {}

type phase struct{ name string }

var (
	waiting = phase{"支払待ち"}
	paid    = phase{"支払済み"}
	ended   = phase{"終了"}
)

// ErrInvalidOrder はサーガ開始に必要な注文ID、正の金額、または時計がないことを示す。
var ErrInvalidOrder = errors.New("注文IDと正の金額が必要です")

// Process は公式 OrderProcessSaga に当たり、注文の関連値と支払・期限の進行を覚える。
type Process struct {
	id       OrderID
	deadline Deadline
	now      func() time.Time
	phase    phase
}

// Start は公式 OrderProcessSaga.on(OrderCreatedEvent) に当たり、期限を決めて決済を指示する。
func Start(event OrderCreated, now func() time.Time) (*Process, ProcessPayment, error) {
	if event.ID.value == "" || event.Amount.yen <= 0 || now == nil {
		return nil, ProcessPayment{}, ErrInvalidOrder
	}
	return &Process{
		id: event.ID, deadline: Deadline{at: now().Add(30 * time.Minute)},
		now: now, phase: waiting,
	}, ProcessPayment(event), nil
}

// OnPaid は公式 OrderProcessSaga.on(PaymentCompletedEvent) に当たり、対象注文の支払を記憶して出荷を指示する。
func (p *Process) OnPaid(event PaymentCompleted) []Command {
	if event.ID != p.id || p.phase != waiting {
		return nil
	}
	p.phase = paid
	return []Command{ShipOrder{ID: p.id}}
}

// OnFailed は公式 OrderProcessSaga.on(PaymentFailedEvent) に当たり、在庫を戻す指示と通知指示を返して終了する。
func (p *Process) OnFailed(event PaymentFailed) []Command {
	if event.ID != p.id || p.phase != waiting {
		return nil
	}
	p.phase = ended
	return []Command{ReleaseInventory{ID: p.id}, NotifyCustomerOfFailure{ID: p.id}}
}

// OnShipped は公式 OrderProcessSaga.on(OrderShippedEvent) に当たり、支払済みの対象注文の追跡を終える。
func (p *Process) OnShipped(event OrderShipped) {
	if event.ID == p.id && p.phase == paid {
		p.phase = ended
	}
}

// Tick は公式 OrderProcessSaga.on(OrderPaymentDeadlineExpired) に当たり、注入した時計で期限に達した支払待ちの注文を取り消す。
func (p *Process) Tick() []Command {
	if p.phase != waiting || p.now().Before(p.deadline.at) {
		return nil
	}
	p.phase = ended
	return []Command{CancelOrder{ID: p.id}}
}

// Summary は公式 OrderSummary に当たり、画面が読む金額・支払・出荷の状態を持つ。
type Summary struct {
	Amount  Amount
	Paid    bool
	Shipped bool
}

// Projection は公式 OrderSummaryProjection に当たり、注文の事実から照会用の行を更新する。
type Projection struct{ orders map[OrderID]Summary }

// NewProjection は公式 OrderSummaryProjection が使うリポジトリに相当する空の照会ストアを作る。
func NewProjection() *Projection {
	return &Projection{orders: make(map[OrderID]Summary)}
}

// OnCreated は公式 OrderSummaryProjection.on(OrderCreatedEvent) に当たり、作成時の金額を記録する。
func (p *Projection) OnCreated(event OrderCreated) {
	if _, exists := p.orders[event.ID]; exists {
		return
	}
	p.orders[event.ID] = Summary{Amount: event.Amount}
}

// ErrMissingOrder は更新イベントに対応する投影行が未作成であることを示す。
var ErrMissingOrder = errors.New("投影に注文がありません")

// OnPaid は公式 OrderSummaryProjection.on(PaymentCompletedEvent) に当たり、照会行を支払済みにする。
func (p *Projection) OnPaid(event PaymentCompleted) error {
	row, exists := p.orders[event.ID]
	if !exists {
		return ErrMissingOrder
	}
	row.Paid = true
	p.orders[event.ID] = row
	return nil
}

// OnShipped は公式 OrderSummaryProjection.on(OrderShippedEvent) に当たり、照会行を出荷済みにする。
func (p *Projection) OnShipped(event OrderShipped) error {
	row, exists := p.orders[event.ID]
	if !exists {
		return ErrMissingOrder
	}
	row.Shipped = true
	p.orders[event.ID] = row
	return nil
}

// Find は公式の OrderSummaryRepository.findById に対応し、投影済みの値を照会する。
func (p *Projection) Find(id OrderID) (Summary, bool) {
	row, exists := p.orders[id]
	return row, exists
}
