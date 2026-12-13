package outbox

import (
	"encoding/json"
	"errors"
	"sync"
	"time"
)

// OrderPlaced は公式 EventDataRepresentationTest.EventData と同じく型、時刻、データを持つ注文の事実。
type OrderPlaced struct {
	Type string     `json:"type"`
	At   time.Time  `json:"timestamp"`
	Data PlacedData `json:"data"`
}

// PlacedData は注文の事実に固有の値。公式 EventDataRepresentationTest.EventData の data に当たる。
type PlacedData struct {
	OrderID string `json:"orderId"`
}

// Order は業務データの現在行。公式 OutboxPatternTest の orders への INSERT に当たる。
type Order struct {
	ID         string
	CustomerID string
}

// ErrDuplicate はID の重複を示す。公式 OutboxPatternTest の主キー制約を模す。
var ErrDuplicate = errors.New("注文IDまたはメッセージIDが重複しています")

// Store は注文と配送待ちの記録を一緒に確定する。公式 OutboxPatternTest の単一トランザクションを模す。
type Store struct {
	mu     sync.Mutex
	orders map[string]Order
	outbox map[string]string
}

// NewStore は公式 OutboxPatternTest の2テーブルに当たる空の注文と Outbox を用意する。
func NewStore() *Store {
	return &Store{orders: make(map[string]Order), outbox: make(map[string]string)}
}

// Place は公式 OutboxPatternTest の2つの INSERT と commit を模す。JSON 化と重複検査を済ませてから両方を書き込む。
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

// Order は確定済みの注文を読む。公式 OutboxPatternTest が件数を調べる注文テーブルに対応する。
func (s *Store) Order(id string) (Order, bool) {
	s.mu.Lock()
	defer s.mu.Unlock()
	order, exists := s.orders[id]
	return order, exists
}

// Message は確定済みの配送待ちメッセージを読む。公式 OutboxPatternTest の outbox テーブルに対応する。
func (s *Store) Message(id string) (string, bool) {
	s.mu.Lock()
	defer s.mu.Unlock()
	payload, exists := s.outbox[id]
	return payload, exists
}
