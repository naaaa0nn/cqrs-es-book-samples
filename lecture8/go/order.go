package deadline

import "time"

type orderID string
type paymentID string

type phase uint8

const (
	awaitingPayment phase = iota
	releasedForShipment
	expired
)

type action uint8

const (
	ship action = iota + 1
	cancel
	refund
)

type instruction struct {
	order   orderID
	payment paymentID
	action  action
}

type order struct {
	id             orderID
	expected       paymentID
	deadline       time.Time
	phase          phase
	refundRequired bool
}

// NewOrder は指定の決済が期限までに確定するのを待つ注文を作る。
func NewOrder(id orderID, expected paymentID, deadline time.Time) order {
	return order{id: id, expected: expected, deadline: deadline, phase: awaitingPayment}
}

func (o order) onDeadline(at time.Time) (order, []instruction) {
	if o.phase != awaitingPayment || at.Before(o.deadline) {
		return o, nil
	}
	o.phase = expired
	return o, []instruction{{order: o.id, action: cancel}}
}

func (o order) onPayment(at time.Time, payment paymentID) (order, []instruction) {
	if payment != o.expected || o.phase == releasedForShipment || o.refundRequired {
		return o, nil
	}
	if o.phase == awaitingPayment && at.Before(o.deadline) {
		o.phase = releasedForShipment
		return o, []instruction{{order: o.id, action: ship}}
	}

	o, pending := o.onDeadline(at)
	o.refundRequired = true
	return o, append(pending, instruction{order: o.id, payment: payment, action: refund})
}
