package outbox

import (
	"encoding/json"
	"errors"
	"testing"
	"time"
)

// TestPlaceStoresOrderAndMessage はイベントの JSON と、注文と配送待ちの記録が一緒に確定することを確かめる。
func TestPlaceStoresOrderAndMessage(t *testing.T) {
	store := NewStore()
	at := time.Date(2026, 1, 2, 9, 0, 0, 0, time.UTC)
	order := Order{ID: "o-1", CustomerID: "c-1"}
	if err := store.Place(order, "m-1", at); err != nil {
		t.Fatal(err)
	}
	if got, ok := store.Order("o-1"); !ok || got != order {
		t.Fatalf("注文 = %v, %v", got, ok)
	}
	payload, ok := store.Message("m-1")
	if !ok {
		t.Fatal("配送待ちのメッセージがない")
	}
	wantJSON := `{"type":"OrderPlaced","timestamp":"2026-01-02T09:00:00Z","data":{"orderId":"o-1"}}`
	if payload != wantJSON {
		t.Fatalf("JSON = %s, want %s", payload, wantJSON)
	}
	var decoded OrderPlaced
	if err := json.Unmarshal([]byte(payload), &decoded); err != nil {
		t.Fatal(err)
	}
	if decoded.Type != "OrderPlaced" || !decoded.At.Equal(at) || decoded.Data.OrderID != "o-1" {
		t.Fatalf("イベント = %+v", decoded)
	}

	if err := store.Place(Order{ID: "o-2", CustomerID: "c-2"}, "m-1", at); !errors.Is(err, ErrDuplicate) {
		t.Fatalf("重複IDの保存結果 = %v", err)
	}
	if _, exists := store.Order("o-2"); exists {
		t.Error("失敗した注文が残った")
	}
	if got, _ := store.Message("m-1"); got != payload {
		t.Error("既存メッセージが上書きされた")
	}

	if err := store.Place(order, "m-2", at); !errors.Is(err, ErrDuplicate) {
		t.Fatalf("重複注文の保存結果 = %v", err)
	}
	if _, exists := store.Message("m-2"); exists {
		t.Error("失敗した注文のメッセージが残った")
	}
}
