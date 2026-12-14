package deadline

import (
	"errors"
	"slices"
	"sync"
	"time"
)

var errUnknownOrder = errors.New("期限または決済結果に対応する注文がありません")

type orderStore struct {
	mu     sync.Mutex
	now    func() time.Time
	orders map[orderID]order
	outbox []instruction
}

// NewOrderStore は受け付けた注文を登録し、期限の判断に使う時計を受け取る。
func NewOrderStore(now func() time.Time, accepted order) *orderStore {
	return &orderStore{now: now, orders: map[orderID]order{accepted.id: accepted}}
}

func (s *orderStore) closeIfDue(id orderID) error {
	return s.change(id, order.onDeadline)
}

func (s *orderStore) captureConfirmed(id orderID, payment paymentID) error {
	return s.change(id, func(current order, at time.Time) (order, []instruction) {
		return current.onPayment(at, payment)
	})
}

func (s *orderStore) change(id orderID, decide func(order, time.Time) (order, []instruction)) error {
	s.mu.Lock()
	defer s.mu.Unlock()

	current, exists := s.orders[id]
	if !exists {
		return errUnknownOrder
	}
	next, pending := decide(current, s.now())
	s.orders[id] = next
	s.outbox = append(s.outbox, pending...)
	return nil
}

func (s *orderStore) queued() []instruction {
	s.mu.Lock()
	defer s.mu.Unlock()

	return slices.Clone(s.outbox)
}
