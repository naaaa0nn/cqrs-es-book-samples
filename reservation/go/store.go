package booking

import (
	"errors"
	"fmt"
	"slices"
	"sync"
)

// ErrConflict は集約を復元した後で保存済みのイベント列が進んだことを示す。
var ErrConflict = errors.New("保存済みの版が変わりました")

// Version は保存済みイベントの件数。公式のイベント連番とは数え始めが異なる教材の期待版。
type Version int

// StreamStore は公式のイベントストアに当たり、集約ごとに確定した事実を保持する。
type StreamStore[ID comparable, Event any] struct {
	mu      sync.Mutex
	streams map[ID][]Event
}

// newStreamStore は集約種別ごとに独立した履歴を用意する。
func newStreamStore[ID comparable, Event any]() *StreamStore[ID, Event] {
	return &StreamStore[ID, Event]{streams: make(map[ID][]Event)}
}

// Load は Axon の集約リポジトリが行う履歴読込に対応し、復元用のイベントと期待版を同時に返す。
func (s *StreamStore[ID, Event]) Load(id ID) ([]Event, Version) {
	s.mu.Lock()
	defer s.mu.Unlock()
	history := slices.Clone(s.streams[id])
	return history, Version(len(history))
}

// Append は Axon が担うイベントの確定を模し、期待版の比較と追記を同じロック内で行う。
func (s *StreamStore[ID, Event]) Append(id ID, expected Version, events []Event) error {
	s.mu.Lock()
	defer s.mu.Unlock()
	history := s.streams[id]
	if current := Version(len(history)); current != expected {
		return fmt.Errorf("%w: 期待 %d、現在 %d", ErrConflict, expected, current)
	}
	s.streams[id] = append(history, events...)
	return nil
}
