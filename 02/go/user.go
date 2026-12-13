package users

import (
	"errors"
	"unicode/utf8"
)

var (
	// ErrInvalidInput は新規コマンドの入力違反を示す。公式 _19 の User.create の検査に当たる。
	ErrInvalidInput = errors.New("ユーザIDと2文字以上の名前が必要です")
	// ErrDeleted は削除済み集約への操作の拒否を示す。公式 _02 の UserAggregate.handle の削除済み判定に当たる。
	ErrDeleted = errors.New("ユーザは削除済みです")
	// ErrBrokenStream は復元できない履歴を示す。公式 _19 の UserAggregateAdapter.on の先頭イベントの検査に対応する。
	ErrBrokenStream = errors.New("ユーザのイベント列を解釈できません")
)

// EventKind は反映や投影の分岐に使う事実の種類。公式 _19 の User.applyEvent が区別するイベント型に当たる。
type EventKind string

const (
	// UserCreated は識別子を設定する作成の事実。公式 _02 の UserCreatedEvent に当たる。
	UserCreated EventKind = "UserCreated"
	// UserRenamed は表示名の変更の事実。公式 _02 の UserUpdatedEvent のうち名前の変更を扱う。
	UserRenamed EventKind = "UserRenamed"
	// UserDeleted は削除済みにする事実。公式 _02 の UserDeletedEvent に当たる。
	UserDeleted EventKind = "UserDeleted"
)

// Event は保存と復元に渡す事実。公式 _19 の UserEvent の各型を種類付きの構造体で表す。
type Event struct {
	Kind   EventKind
	UserID string
	Name   string
}

// User は後続の判断に必要な ID と削除フラグを持つ集約。公式 _19 の User に対応する。
type User struct {
	id      string
	deleted bool
	version int
	pending []Event
}

// CreateUser は入力を検査して作成の事実を起こす。公式 _19 の User.create とアダプターの apply 呼び出しに対応する。
func CreateUser(id, name string) (*User, error) {
	if id == "" || !validName(name) {
		return nil, ErrInvalidInput
	}
	user := &User{}
	user.raise(Event{Kind: UserCreated, UserID: id, Name: name})
	return user, nil
}

// Rename は削除済みかと新しい名前を検査し、改名の事実を起こす。公式 _19 の User.update に対応する。
func (u *User) Rename(name string) error {
	if u.deleted {
		return ErrDeleted
	}
	if !validName(name) {
		return ErrInvalidInput
	}
	u.raise(Event{Kind: UserRenamed, UserID: u.id, Name: name})
	return nil
}

// Delete は未削除の場合に削除の事実を起こす。公式 _02 の UserAggregate.handle の削除コマンドに対応する。
func (u *User) Delete() error {
	if u.deleted {
		return ErrDeleted
	}
	u.raise(Event{Kind: UserDeleted, UserID: u.id})
	return nil
}

// validName は新規コマンドに使う教材の名前の規則。公式 _19 の User.create のメール検査と同じく判断側に置く。
func validName(name string) bool {
	return utf8.ValidString(name) && utf8.RuneCountInString(name) >= 2
}

// raise は新規イベントを反映して保存待ちに積む。公式 _02 の AggregateLifecycle.apply 呼び出しに当たる。
func (u *User) raise(event Event) {
	u.apply(event)
	u.pending = append(u.pending, event)
}

// apply は新規の事実と履歴を同じ規則で状態に写す。公式 _19 の User.applyEvent に対応する。
func (u *User) apply(event Event) {
	switch event.Kind {
	case UserCreated:
		u.id = event.UserID
	case UserDeleted:
		u.deleted = true
	}
	u.version++
}

// Rehydrate は列を順に適用して集約を復元する。公式 _19 の UserAggregateAdapter.on と同じく先頭の作成を確認する。
func Rehydrate(events []Event) (*User, error) {
	if len(events) == 0 || events[0].Kind != UserCreated || events[0].UserID == "" {
		return nil, ErrBrokenStream
	}
	user := &User{}
	for i, event := range events {
		if event.UserID != events[0].UserID || !knownKind(event.Kind) ||
			(i > 0 && event.Kind == UserCreated) {
			return nil, ErrBrokenStream
		}
		user.apply(event)
	}
	return user, nil
}

// knownKind は復元で解釈できるイベントの種類を検査する。公式 _19 の User.applyEvent の既知の分岐に当たる。
func knownKind(kind EventKind) bool {
	return kind == UserCreated || kind == UserRenamed || kind == UserDeleted
}
