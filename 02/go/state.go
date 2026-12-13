package users

// CurrentUser は状態保存の例で、業務データを現在行から復元する。
type CurrentUser struct {
	ID      string
	Name    string
	Deleted bool
	Version int
}

type StateStore struct {
	rows   map[string]CurrentUser
	events []Event
}

// NewStateStore は既存の現在行を持つ、単一実行者向けの模型を作る。
func NewStateStore(row CurrentUser) *StateStore {
	return &StateStore{rows: map[string]CurrentUser{row.ID: row}}
}

func (s *StateStore) Load(id string) (CurrentUser, error) {
	row, found := s.rows[id]
	if !found {
		return CurrentUser{}, ErrNotFound
	}
	return row, nil
}

// Delete は現在行を読み、判断後に上書き保存し、通知や監査向けの事実を別に記録する。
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
