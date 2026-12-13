package booking

import (
	"errors"
	"fmt"
	"slices"
	"sync"
)

var ErrConflict = errors.New("保存済みの版が変わりました")

type Version int

type StreamStore[ID comparable, Event any] struct {
	mu      sync.Mutex
	streams map[ID][]Event
}

func newStreamStore[ID comparable, Event any]() *StreamStore[ID, Event] {
	return &StreamStore[ID, Event]{streams: make(map[ID][]Event)}
}

func (s *StreamStore[ID, Event]) Load(id ID) ([]Event, Version) {
	s.mu.Lock()
	defer s.mu.Unlock()
	history := slices.Clone(s.streams[id])
	return history, Version(len(history))
}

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
