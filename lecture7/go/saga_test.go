package checkout

import (
	"reflect"
	"testing"
)

// TestReleaseWaitsForMatchingFacts は対象の在庫解放を一度だけ依頼し、完了まで待つことを確かめる。
func TestReleaseWaitsForMatchingFacts(t *testing.T) {
	records := NewJournal()
	const pay paymentID = "pay-7"
	const reservation reservationID = "hold-7"
	const auth authorizationID = "auth-7"
	start := fact{id: "e-1", payment: pay, kind: checkoutStarted, authorization: auth, reservation: reservation}
	stale := fact{id: "old-result", payment: pay, kind: cardDeclined, authorization: "auth-old"}
	for _, event := range []fact{
		start, start,
		{id: "other-1", payment: "pay-8", kind: checkoutStarted, authorization: "auth-8", reservation: "hold-8"},
		stale,
	} {
		if err := records.receive(event); err != nil {
			t.Fatal(err)
		}
	}
	releaseKey := commandKey{pay, releaseReservation}
	if _, exists := records.outbox[releaseKey]; exists {
		t.Fatal("別の決済試行の拒否で在庫解放を依頼した")
	}
	decline := fact{id: "e-2", parent: "cmd-2", payment: pay, kind: cardDeclined, authorization: auth}
	reissued := decline
	reissued.id = "e-2b"
	wrongRelease := fact{id: "wrong-release", payment: pay, kind: reservationReleased, reservation: "hold-8"}
	for _, event := range []fact{decline, decline, reissued, wrongRelease} {
		if err := records.receive(event); err != nil {
			t.Fatal(err)
		}
	}
	want := command{key: releaseKey, causedBy: decline.id, reservation: reservation}
	if records.sagas[pay].phase != awaitingRelease || records.outbox[releaseKey] != want || len(records.outbox) != 3 {
		t.Fatalf("解放を待つ段階 = %v、送信待ち = %v", records.sagas[pay], records.outbox)
	}
	released := fact{id: "e-3", parent: "cmd-3", payment: pay, kind: reservationReleased, reservation: reservation}
	if err := records.receive(released); err != nil {
		t.Fatal(err)
	}
	if records.sagas[pay].phase != closed || records.sagas["pay-8"].phase != awaitingCard {
		t.Fatalf("解放確認後の進行 = %v", records.sagas)
	}
	history := records.history()
	wantTrace := []fact{start, stale, decline, reissued, wrongRelease, released}
	first := trace(history, pay)
	if !reflect.DeepEqual(first, wantTrace) || !reflect.DeepEqual(first, trace(history, pay)) ||
		len(records.outbox) != 3 {
		t.Fatalf("追跡結果 = %v、送信待ち = %v", first, records.outbox)
	}
}
