package users

import (
	"errors"
	"sync"
)

var (
	// ErrNotFound はロードすべき履歴がないことを示す。公式 _02 の既存集約へのコマンド配送で必要な対象の特定に対応する。
	ErrNotFound = errors.New("ユーザが見つかりません")
	// ErrConflict は読み込んだ版と保存時の版が違うことを示す。公式 _17 が確認する集約内連番を使った追記の制約を模す。
	ErrConflict = errors.New("ユーザの保存済みバージョンが変わりました")
)

// Store は集約ごとのイベント列を保存する。公式 _02 の履歴を管理する Axon のイベントストアの役割を模す。
type Store struct {
	mu      sync.Mutex
	streams map[string][]Event
}

// NewStore は公式 _02 のイベントストアに対応する空のメモリ内ストアを用意する。
func NewStore() *Store {
	return &Store{streams: make(map[string][]Event)}
}

// Load は保存済みの事実から集約を復元する。公式 _19 の UserAggregateAdapter.on に Axon が履歴を渡す経路に対応する。
func (s *Store) Load(id string) (*User, error) {
	events := s.Events(id)
	if len(events) == 0 {
		return nil, ErrNotFound
	}
	return Rehydrate(events)
}

// Save は期待版の照合と追記を同じ排他区間で行う。公式 _17 が確認する集約内連番の一意制約に対応する。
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

// Events は保存済みの列をコピーして返す。公式 _17 の EventStoreSequenceIntegrationTest が読む集約別の列に当たる。
func (s *Store) Events(id string) []Event {
	s.mu.Lock()
	defer s.mu.Unlock()
	return append([]Event(nil), s.streams[id]...)
}

// Project は公式 _02 の UserProjection.on がイベントごとに更新する検索結果を、一人分の履歴からその場で組み立てる。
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
