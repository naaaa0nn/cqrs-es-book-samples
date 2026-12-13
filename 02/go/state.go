package users

// CurrentUser は現在行から復元する状態保存の例。公式 _02 の UserAggregate がイベント列から復元する状態と比較する。
type CurrentUser struct {
	ID      string
	Name    string
	Deleted bool
	Version int
}

// StateStore は現在行を復元元とし、イベントを別に記録する独自例。公式 _02 の履歴への追記と比較する。
type StateStore struct {
	rows   map[string]CurrentUser
	events []Event
}

// NewStateStore は既存の現在行で初期化する。公式 _02 の作成イベントによる初期化と比較する。
func NewStateStore(row CurrentUser) *StateStore {
	return &StateStore{rows: map[string]CurrentUser{row.ID: row}}
}

// Load は現在行から判断の材料を得る。公式 _02 では Axon が UserAggregate.on に履歴を渡して材料を復元する。
func (s *StateStore) Load(id string) (CurrentUser, error) {
	row, found := s.rows[id]
	if !found {
		return CurrentUser{}, ErrNotFound
	}
	return row, nil
}

// Delete は現在行を読んで判断し、行を上書きして事実を記録する。公式 _02 の UserAggregate.handle が削除イベントを追記対象にする経路と比較する。
func (s *StateStore) Delete(id string) error {
	row, err := s.Load(id)
	if err != nil {
		return err
	}
	if row.Deleted {
		return ErrDeleted
	}
	row.Deleted = true
	row.Version++
	s.rows[id] = row
	s.events = append(s.events, Event{Kind: UserDeleted, UserID: id})
	return nil
}
