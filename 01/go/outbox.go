package outbox

import (
	"encoding/json"
	"errors"
	"sync"
	"time"
)

// OrderPlaced は発生した注文を表す。値を JSON にすると配送先でも読める。
type OrderPlaced struct {
	Type string     `json:"type"`
	At   time.Time  `json:"timestamp"`
	Data PlacedData `json:"data"`
}

type PlacedData struct {
	OrderID string `json:"orderId"`
}

type Order struct {
	ID         string
	CustomerID string
}

var ErrDuplicate = errors.New("注文IDまたはメッセージIDが重複しています")

type Store struct {
	mu     sync.Mutex
	orders map[string]Order
	outbox map[string]string
}

func NewStore() *Store {
	return &Store{orders: make(map[string]Order), outbox: make(map[string]string)}
}

// Place は両方の書き込みを準備し、失敗しうる処理が済んでから一括で公開する。
func (s *Store) Place(order Order, messageID string, at time.Time) error {
	event := OrderPlaced{Type: "OrderPlaced", At: at, Data: PlacedData{OrderID: order.ID}}
	payload, err := json.Marshal(event)
	if err != nil {
		return err
	}

	s.mu.Lock()
	defer s.mu.Unlock()
	if _, exists := s.orders[order.ID]; exists {
		return ErrDuplicate
	}
	if _, exists := s.outbox[messageID]; exists {
		return ErrDuplicate
	}
	s.orders[order.ID] = order
	s.outbox[messageID] = string(payload)
	return nil
}

func (s *Store) Order(id string) (Order, bool) {
	s.mu.Lock()
	defer s.mu.Unlock()
	order, exists := s.orders[id]
	return order, exists
}

func (s *Store) Message(id string) (string, bool) {
	s.mu.Lock()
	defer s.mu.Unlock()
	payload, exists := s.outbox[id]
	return payload, exists
}
