package booking

import (
	"errors"
	"fmt"
	"slices"
	"sync"

	"github.com/naaaa0nn/cqrs-es-book-samples/lecture/go/reservation"
)

var (
	// ErrNotFound は指定した予約の履歴が存在しないことを表す。
	ErrNotFound = errors.New("予約が見つかりません")
	// ErrConflict は読み込み時の版から予約の履歴が進んだことを表す。
	ErrConflict = errors.New("保存済みの版が変わりました")
)

// Version は予約の履歴で保存済みのイベントの件数を表す。
type Version int

// MemoryStore は予約ごとの確定済み履歴をメモリに保持する。
type MemoryStore struct {
	mu      sync.Mutex
	streams map[string][]reservation.Event
}

// NewMemoryStore は予約の履歴がまだない保存先を用意する。
func NewMemoryStore() *MemoryStore {
	return &MemoryStore{streams: make(map[string][]reservation.Event)}
}

// Load は指定した予約の確定済みの履歴と版を返す。
func (s *MemoryStore) Load(id string) ([]reservation.Event, Version, error) {
	s.mu.Lock()
	defer s.mu.Unlock()

	history := s.streams[id]
	if len(history) == 0 {
		return nil, 0, ErrNotFound
	}
	return slices.Clone(history), Version(len(history)), nil
}

// Append は期待版を照合し、予約の変更をまとめて確定する。
func (s *MemoryStore) Append(id string, expectedVersion Version, events ...reservation.Event) error {
	s.mu.Lock()
	defer s.mu.Unlock()

	history := s.streams[id]
	version := Version(len(history))
	if version != expectedVersion {
		return fmt.Errorf("%w: 期待 %d、現在 %d", ErrConflict, expectedVersion, version)
	}
	s.streams[id] = append(history, events...)
	return nil
}
