package booking

import (
	"errors"
	"time"

	"github.com/naaaa0nn/cqrs-es-book-samples/lecture/go/reservation"
)

// Store は一回の追記をまとめて確定する。ErrConflict の場合、その追記は確定していない。
type Store interface {
	// Load は指定した予約の確定済みの履歴と版を読む。
	Load(id string) ([]reservation.Event, Version, error)
	// Append は期待版が一致した予約の変更をまとめて確定する。
	Append(id string, expectedVersion Version, events ...reservation.Event) error
}

// Bookings は予約の依頼を判断から確定まで進める。
type Bookings struct {
	store Store
}

// NewBookings は指定した履歴の保存先を使う予約処理を用意する。
func NewBookings(store Store) Bookings {
	return Bookings{store: store}
}

// Create は予約の作成を判断し、最初のイベントを確定する。
func (b Bookings) Create(id string, start time.Time) error {
	created, err := reservation.Create(id, start)
	if err != nil {
		return err
	}
	return b.store.Append(id, 0, created)
}

// Cancel は取消の可否を判断し、取消イベントを確定する。
func (b Bookings) Cancel(id string, at time.Time) error {
	return b.change(id, func(r reservation.Reservation) ([]reservation.Event, error) {
		cancelled, err := r.Cancel(at)
		if err != nil {
			return nil, err
		}
		return []reservation.Event{cancelled}, nil
	})
}

// RescheduleAndFix は開始時刻の変更と時刻の固定をまとめて保存する。
func (b Bookings) RescheduleAndFix(id string, start, at time.Time) error {
	return b.change(id, func(r reservation.Reservation) ([]reservation.Event, error) {
		return r.RescheduleAndFix(start, at)
	})
}

func (b Bookings) change(id string, decide func(reservation.Reservation) ([]reservation.Event, error)) error {
	const maxAttempts = 2
	for range maxAttempts {
		history, version, loadErr := b.store.Load(id)
		if loadErr != nil {
			return loadErr
		}
		r, err := reservation.Rehydrate(history)
		if err != nil {
			return err
		}
		events, err := decide(r)
		if err != nil {
			return err
		}
		appendErr := b.store.Append(id, version, events...)
		if !errors.Is(appendErr, ErrConflict) {
			return appendErr
		}
	}
	return ErrConflict
}
