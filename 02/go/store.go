package users

import (
	"errors"
	"sync"
)

var (
	ErrNotFound = errors.New("ユーザが見つかりません")
	ErrConflict = errors.New("ユーザの保存済みバージョンが変わりました")
)

type Store struct {
	mu      sync.Mutex
	streams map[string][]Event
}

func NewStore() *Store {
	return &Store{streams: make(map[string][]Event)}
}

func (s *Store) Load(id string) (*User, error) {
	events := s.Events(id)
	if len(events) == 0 {
		return nil, ErrNotFound
	}
	return Rehydrate(events)
}

// Save は期待版の照合と追記を同じ排他区間で行う。
func (s *Store) Save(user *User) error {
	if len(user.pending) == 0 {
		return nil
	}
	s.mu.Lock()
	defer s.mu.Unlock()

	saved := s.streams[user.id]
	if len(saved) != user.version-len(user.pending) {
		return ErrConflict
	}
	s.streams[user.id] = append(saved, user.pending...)
	user.pending = nil
	return nil
}

func (s *Store) Events(id string) []Event {
	s.mu.Lock()
	defer s.mu.Unlock()
	return append([]Event(nil), s.streams[id]...)
}

// Project は保存済みの1ユーザ分の列から検索用の現在名を作る。
func Project(events []Event) (name string, found bool) {
	for _, event := range events {
		switch event.Kind {
		case UserCreated, UserRenamed:
			name, found = event.Name, true
		case UserDeleted:
			name, found = "", false
		}
	}
	return name, found
}
