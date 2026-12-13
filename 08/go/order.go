package order

import (
	"errors"
	"time"
)

type OrderID struct{ value string }
type Amount struct{ yen int }
type Deadline struct{ at time.Time }

type OrderCreated struct {
	ID     OrderID
	Amount Amount
}

type PaymentCompleted struct{ ID OrderID }
type PaymentFailed struct{ ID OrderID }
type OrderShipped struct{ ID OrderID }
type CancelOrder struct{ ID OrderID }
type ReleaseInventory struct{ ID OrderID }
type NotifyCustomerOfFailure struct{ ID OrderID }
type ShipOrder struct{ ID OrderID }

type ProcessPayment struct {
	ID     OrderID
	Amount Amount
}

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

var ErrInvalidOrder = errors.New("注文IDと正の金額が必要です")

type Process struct {
	id       OrderID
	deadline Deadline
	now      func() time.Time
	phase    phase
}

func Start(event OrderCreated, now func() time.Time) (*Process, ProcessPayment, error) {
	if event.ID.value == "" || event.Amount.yen <= 0 || now == nil {
		return nil, ProcessPayment{}, ErrInvalidOrder
	}
	return &Process{
		id: event.ID, deadline: Deadline{at: now().Add(30 * time.Minute)},
		now: now, phase: waiting,
	}, ProcessPayment(event), nil
}

func (p *Process) OnPaid(event PaymentCompleted) []Command {
	if event.ID != p.id || p.phase != waiting {
		return nil
	}
	p.phase = paid
	return []Command{ShipOrder{ID: p.id}}
}

func (p *Process) OnFailed(event PaymentFailed) []Command {
	if event.ID != p.id || p.phase != waiting {
		return nil
	}
	p.phase = ended
	return []Command{ReleaseInventory{ID: p.id}, NotifyCustomerOfFailure{ID: p.id}}
}

func (p *Process) OnShipped(event OrderShipped) {
	if event.ID == p.id && p.phase == paid {
		p.phase = ended
	}
}

// Tick は時計を読み、期限に到達したサーガを進める。
func (p *Process) Tick() []Command {
	if p.phase != waiting || p.now().Before(p.deadline.at) {
		return nil
	}
	p.phase = ended
	return []Command{CancelOrder{ID: p.id}}
}

type Summary struct {
	Amount  Amount
	Paid    bool
	Shipped bool
}

type Projection struct{ orders map[OrderID]Summary }

func NewProjection() *Projection {
	return &Projection{orders: make(map[OrderID]Summary)}
}

func (p *Projection) OnCreated(event OrderCreated) {
	if _, exists := p.orders[event.ID]; exists {
		return
	}
	p.orders[event.ID] = Summary{Amount: event.Amount}
}

var ErrMissingOrder = errors.New("投影に注文がありません")

func (p *Projection) OnPaid(event PaymentCompleted) error {
	row, exists := p.orders[event.ID]
	if !exists {
		return ErrMissingOrder
	}
	row.Paid = true
	p.orders[event.ID] = row
	return nil
}

func (p *Projection) OnShipped(event OrderShipped) error {
	row, exists := p.orders[event.ID]
	if !exists {
		return ErrMissingOrder
	}
	row.Shipped = true
	p.orders[event.ID] = row
	return nil
}

func (p *Projection) Find(id OrderID) (Summary, bool) {
	row, exists := p.orders[id]
	return row, exists
}
