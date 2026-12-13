package reservation

import (
	"errors"
	"time"
)

var (
	// ErrInvalidReservation は予約 ID または開始時刻を欠く予約を表す。
	ErrInvalidReservation = errors.New("予約 ID と開始時刻が必要です")
	// ErrInvalidTime は操作時刻と開始時刻の関係が変更の条件を満たさないことを表す。
	ErrInvalidTime = errors.New("操作時刻と開始時刻の関係が不正です")
	// ErrAlreadyCancelled は予約がすでに取り消されていることを表す。
	ErrAlreadyCancelled = errors.New("予約は取消済みです")
	// ErrAlreadyFixed は開始時刻がすでに固定されていることを表す。
	ErrAlreadyFixed = errors.New("予約の開始時刻は固定済みです")
	// ErrTooLateToFix は時刻の固定に必要な開始までの時間が足りないことを表す。
	ErrTooLateToFix = errors.New("時刻の固定には開始まで30分以上必要です")
	// ErrInvalidHistory は履歴から予約を復元できないことを表す。
	ErrInvalidHistory = errors.New("予約の履歴を解釈できません")
)

// Event は予約の作成・時刻変更・時刻固定・取消を表す。
type Event interface{ reservationEvent() }

// Created は予約が開始時刻を指定して作成されたことを表す。
type Created struct {
	// ID は作成された予約を識別する。
	ID string
	// Start は作成時の開始時刻を表す。
	Start time.Time
}

// Rescheduled は予約の開始時刻が変更されたことを表す。
type Rescheduled struct {
	// Start は変更後の開始時刻を表す。
	Start time.Time
}

// TimeFixed は予約の開始時刻が固定されたことを表す。
type TimeFixed struct{}

// Cancelled は予約が取り消されたことを表す。
type Cancelled struct {
	// At は受け付けた取消の操作時刻を表す。
	At time.Time
}

func (Created) reservationEvent()     {}
func (Rescheduled) reservationEvent() {}
func (TimeFixed) reservationEvent()   {}
func (Cancelled) reservationEvent()   {}

// Reservation は開始時刻の変更・固定と取消を判断するための状態を持つ。
type Reservation struct {
	id        string
	start     time.Time
	fixed     bool
	cancelled bool
}

// Create は予約を作成できるかを判断し、作成イベントを返す。
func Create(id string, start time.Time) (Created, error) {
	if id == "" || start.IsZero() {
		return Created{}, ErrInvalidReservation
	}
	return Created{ID: id, Start: start}, nil
}

// NewReservation は作成イベントに記録された ID と開始時刻で予約を組み立てる。
func NewReservation(created Created) Reservation {
	return Reservation{id: created.ID, start: created.Start}
}

// Cancel は予約を取り消せるかを判断し、取消イベントを返す。
func (r Reservation) Cancel(at time.Time) (Cancelled, error) {
	if err := r.canChangeAt(at); err != nil {
		return Cancelled{}, err
	}
	return Cancelled{At: at}, nil
}

// RescheduleAndFix は変更後の開始時刻を固定できる場合に、二つの変更をまとめて返す。
func (r Reservation) RescheduleAndFix(start, at time.Time) ([]Event, error) {
	moved, err := r.reschedule(start, at)
	if err != nil {
		return nil, err
	}
	fixed, err := r.evolve(moved).fixTime(at)
	if err != nil {
		return nil, err
	}
	return []Event{moved, fixed}, nil
}

func (r Reservation) reschedule(start, at time.Time) (Rescheduled, error) {
	if err := r.canChangeAt(at); err != nil {
		return Rescheduled{}, err
	}
	if r.fixed {
		return Rescheduled{}, ErrAlreadyFixed
	}
	if !start.After(at) {
		return Rescheduled{}, ErrInvalidTime
	}
	return Rescheduled{Start: start}, nil
}

func (r Reservation) fixTime(at time.Time) (TimeFixed, error) {
	if r.start.Sub(at) < 30*time.Minute {
		return TimeFixed{}, ErrTooLateToFix
	}
	return TimeFixed{}, nil
}

func (r Reservation) canChangeAt(at time.Time) error {
	if r.id == "" {
		return ErrInvalidReservation
	}
	if r.cancelled {
		return ErrAlreadyCancelled
	}
	if at.IsZero() || !at.Before(r.start) {
		return ErrInvalidTime
	}
	return nil
}

// Rehydrate は履歴のイベントを順に反映して予約を復元する。
func Rehydrate(history []Event) (Reservation, error) {
	if len(history) == 0 {
		return Reservation{}, ErrInvalidHistory
	}
	created, ok := history[0].(Created)
	if !ok || created.ID == "" || created.Start.IsZero() {
		return Reservation{}, ErrInvalidHistory
	}
	r := NewReservation(created)
	for _, event := range history[1:] {
		switch event.(type) {
		case Rescheduled, TimeFixed, Cancelled:
			r = r.evolve(event)
		default:
			return Reservation{}, ErrInvalidHistory
		}
	}
	return r, nil
}

func (r Reservation) evolve(event Event) Reservation {
	switch fact := event.(type) {
	case Rescheduled:
		r.start = fact.Start
	case TimeFixed:
		r.fixed = true
	case Cancelled:
		r.cancelled = true
	}
	return r
}
