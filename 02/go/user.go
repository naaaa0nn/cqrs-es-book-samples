package users

import (
	"errors"
	"unicode/utf8"
)

var (
	ErrInvalidInput = errors.New("ユーザIDと2文字以上の名前が必要です")
	ErrDeleted      = errors.New("ユーザは削除済みです")
	ErrBrokenStream = errors.New("ユーザのイベント列を解釈できません")
)

type EventKind string

const (
	UserCreated EventKind = "UserCreated"
	UserRenamed EventKind = "UserRenamed"
	UserDeleted EventKind = "UserDeleted"
)

type Event struct {
	Kind   EventKind
	UserID string
	Name   string
}

type User struct {
	id      string
	deleted bool
	version int
	pending []Event
}

func CreateUser(id, name string) (*User, error) {
	if id == "" || !validName(name) {
		return nil, ErrInvalidInput
	}
	user := &User{}
	user.raise(Event{Kind: UserCreated, UserID: id, Name: name})
	return user, nil
}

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

func (u *User) Delete() error {
	if u.deleted {
		return ErrDeleted
	}
	u.raise(Event{Kind: UserDeleted, UserID: u.id})
	return nil
}

func validName(name string) bool {
	return utf8.ValidString(name) && utf8.RuneCountInString(name) >= 2
}

// raise は新しく起こしたイベントを状態に反映し、保存待ちに加える。
func (u *User) raise(event Event) {
	u.apply(event)
	u.pending = append(u.pending, event)
}

// apply は事実を写す。名前は後続の判断に使わないので、集約の状態に保持しない。
func (u *User) apply(event Event) {
	switch event.Kind {
	case UserCreated:
		u.id = event.UserID
	case UserDeleted:
		u.deleted = true
	}
	u.version++
}

// Rehydrate は列の識別子・種類・先頭を確認してから、各事実を状態に写す。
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

func knownKind(kind EventKind) bool {
	return kind == UserCreated || kind == UserRenamed || kind == UserDeleted
}
