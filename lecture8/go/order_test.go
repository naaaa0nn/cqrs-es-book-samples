package deadline

import (
	"slices"
	"sync"
	"testing"
	"time"
)

// TestDeadlineAndLateCapture は期限通知の順序によらず支払結果を期限で判定することを確かめる。
func TestDeadlineAndLateCapture(t *testing.T) {
	cutoff := time.Date(2030, 4, 8, 10, 30, 0, 0, time.UTC)
	const id orderID = "o-1"
	const pay paymentID = "pay-1"
	shipping := instruction{order: id, action: ship}
	cancellation := instruction{order: id, action: cancel}
	refundRequest := instruction{order: id, payment: pay, action: refund}

	for _, tc := range []struct {
		name       string
		offset     time.Duration
		timerFirst bool
		want       []instruction
	}{
		{"10:29 に確定結果を反映", -time.Minute, false, []instruction{shipping}},
		{"10:30 に期限が先、10:31 に決済結果", time.Minute, true, []instruction{cancellation, refundRequest}},
		{"10:31 に決済結果が先、期限通知が遅延", time.Minute, false, []instruction{cancellation, refundRequest}},
		{"10:30 ちょうどに確定結果を反映", 0, false, []instruction{cancellation, refundRequest}},
	} {
		t.Run(tc.name, func(t *testing.T) {
			now := cutoff.Add(-time.Minute)
			store := NewOrderStore(func() time.Time { return now }, NewOrder(id, pay, cutoff))
			if err := store.closeIfDue(id); err != nil {
				t.Fatal(err)
			}
			if err := store.captureConfirmed(id, "old-payment"); err != nil {
				t.Fatal(err)
			}
			if len(store.queued()) != 0 {
				t.Fatal("期限前の通知または別決済で指示が出た")
			}
			if tc.timerFirst {
				now = cutoff
				if err := store.closeIfDue(id); err != nil {
					t.Fatal(err)
				}
				if got := store.queued(); !slices.Equal(got, []instruction{cancellation}) {
					t.Fatalf("期限到達時の指示 = %v", got)
				}
			}
			now = cutoff.Add(tc.offset)
			if err := store.captureConfirmed(id, pay); err != nil {
				t.Fatal(err)
			}
			now = cutoff.Add(2 * time.Minute)
			var workers sync.WaitGroup
			workers.Go(func() {
				if err := store.closeIfDue(id); err != nil {
					t.Error(err)
				}
			})
			workers.Go(func() {
				if err := store.captureConfirmed(id, pay); err != nil {
					t.Error(err)
				}
			})
			workers.Wait()
			if got := store.queued(); !slices.Equal(got, tc.want) {
				t.Fatalf("送信待ち = %v、期待 = %v", got, tc.want)
			}
		})
	}
}

// TestConcurrentDeadlineAndCapture は期限ちょうどの競合が取消と返金を一件ずつ残すことを確かめる。
func TestConcurrentDeadlineAndCapture(t *testing.T) {
	cutoff := time.Date(2030, 4, 8, 10, 30, 0, 0, time.UTC)
	const id orderID = "o-1"
	const pay paymentID = "pay-1"
	store := NewOrderStore(func() time.Time { return cutoff }, NewOrder(id, pay, cutoff))

	var workers sync.WaitGroup
	workers.Go(func() {
		if err := store.closeIfDue(id); err != nil {
			t.Error(err)
		}
	})
	workers.Go(func() {
		if err := store.captureConfirmed(id, pay); err != nil {
			t.Error(err)
		}
	})
	workers.Wait()

	want := []instruction{{order: id, action: cancel}, {order: id, payment: pay, action: refund}}
	if got := store.queued(); !slices.Equal(got, want) {
		t.Fatalf("同時処理後の送信待ち = %v、期待 = %v", got, want)
	}
}
