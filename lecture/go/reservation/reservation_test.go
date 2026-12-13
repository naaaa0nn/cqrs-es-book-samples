package reservation

import (
	"errors"
	"slices"
	"testing"
	"time"
)

func morning(hour, minute int) time.Time {
	return time.Date(2030, 4, 8, hour, minute, 0, 0, time.UTC)
}

// TestCreateAndNewReservation は作成の判断と作成イベントからの組み立てを確かめる。
func TestCreateAndNewReservation(t *testing.T) {
	for _, tc := range []struct {
		name  string
		id    string
		start time.Time
		want  error
	}{
		{"開始時刻を指定", "r-1", morning(10, 0), nil},
		{"ID がない", "", morning(10, 0), ErrInvalidReservation},
		{"開始時刻がない", "r-1", time.Time{}, ErrInvalidReservation},
	} {
		t.Run(tc.name, func(t *testing.T) {
			event, err := Create(tc.id, tc.start)
			if !errors.Is(err, tc.want) {
				t.Fatalf("作成の判断 = %v、期待 = %v", err, tc.want)
			}
			if tc.want != nil {
				return
			}
			if event != (Created{ID: tc.id, Start: tc.start}) {
				t.Fatalf("作成イベント = %+v", event)
			}
			if r := NewReservation(event); r != (Reservation{id: tc.id, start: tc.start}) {
				t.Fatalf("組み立てた予約 = %+v", r)
			}
		})
	}
}

// TestDecisionsLeaveReservationUnchanged は判断が渡された予約を変えずにイベントを返すことを確かめる。
func TestDecisionsLeaveReservationUnchanged(t *testing.T) {
	for _, tc := range []struct {
		name string
		run  func(*Reservation) ([]Event, error)
		want []Event
	}{
		{"取消", func(r *Reservation) ([]Event, error) {
			event, err := r.Cancel(morning(9, 45))
			return []Event{event}, err
		}, []Event{Cancelled{At: morning(9, 45)}}},
		{"時刻変更と固定", func(r *Reservation) ([]Event, error) {
			return r.RescheduleAndFix(morning(11, 0), morning(9, 45))
		}, []Event{Rescheduled{Start: morning(11, 0)}, TimeFixed{}}},
	} {
		t.Run(tc.name, func(t *testing.T) {
			r := NewReservation(Created{ID: "r-1", Start: morning(10, 0)})
			before := r
			events, err := tc.run(&r)
			if err != nil || !slices.Equal(events, tc.want) || r != before {
				t.Fatalf("イベント = %v、エラー = %v、判断後 = %+v", events, err, r)
			}
		})
	}
}

// TestRescheduleRejectsNonFutureStart は操作時刻以前への変更を拒否することを確かめる。
func TestRescheduleRejectsNonFutureStart(t *testing.T) {
	for _, tc := range []struct {
		name  string
		start time.Time
	}{
		{"操作時刻より前", morning(9, 44)},
		{"操作時刻と同じ", morning(9, 45)},
	} {
		t.Run(tc.name, func(t *testing.T) {
			r := NewReservation(Created{ID: "r-1", Start: morning(10, 0)})
			events, err := r.RescheduleAndFix(tc.start, morning(9, 45))
			if !errors.Is(err, ErrInvalidTime) || len(events) != 0 {
				t.Fatalf("イベント = %v、エラー = %v", events, err)
			}
		})
	}
}

// TestRehydrateRejectsInvalidHistory は作成から始まる履歴として解釈できない列を拒否することを確かめる。
func TestRehydrateRejectsInvalidHistory(t *testing.T) {
	created := Created{ID: "r-1", Start: morning(10, 0)}
	for _, tc := range []struct {
		name    string
		history []Event
	}{
		{"空", nil},
		{"先頭が作成以外", []Event{TimeFixed{}}},
		{"作成に ID がない", []Event{Created{Start: created.Start}}},
		{"作成に開始時刻がない", []Event{Created{ID: created.ID}}},
		{"作成が重複", []Event{created, created}},
		{"解釈できないイベント", []Event{created, nil}},
	} {
		t.Run(tc.name, func(t *testing.T) {
			r, err := Rehydrate(tc.history)
			if !errors.Is(err, ErrInvalidHistory) || r != (Reservation{}) {
				t.Fatalf("予約 = %+v、エラー = %v", r, err)
			}
		})
	}
}
