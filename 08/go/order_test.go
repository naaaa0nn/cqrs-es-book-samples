package order

import (
	"errors"
	"reflect"
	"testing"
	"time"
)

// TestDeadlineAndLatePayment は期限ちょうどで一度だけ取消を指示し、その後に出荷しないことを確かめる。
func TestDeadlineAndLatePayment(t *testing.T) {
	now := time.Date(2030, 1, 1, 10, 0, 0, 0, time.UTC)
	id := OrderID{"o-1"}
	process, payment, err := Start(OrderCreated{id, Amount{2400}}, func() time.Time { return now })
	if err != nil || payment != (ProcessPayment{id, Amount{2400}}) {
		t.Fatalf("決済指示 = %+v, %v", payment, err)
	}
	now = now.Add(29 * time.Minute)
	if got := process.Tick(); len(got) != 0 {
		t.Fatalf("期限前 = %v", got)
	}
	now = now.Add(time.Minute)
	if got := process.Tick(); !reflect.DeepEqual(got, []Command{CancelOrder{id}}) {
		t.Fatalf("期限到達 = %v", got)
	}
	if got := process.OnPaid(PaymentCompleted{id}); len(got) != 0 {
		t.Fatalf("取消後に出荷を指示した = %v", got)
	}
	if got := process.Tick(); len(got) != 0 {
		t.Fatalf("期限処理の重複 = %v", got)
	}
}

// TestPaidOrderProjectsAndDoesNotTimeOut は支払済みの注文が時間切れにならず、作成から出荷までが照会に反映されることを確かめる。
func TestPaidOrderProjectsAndDoesNotTimeOut(t *testing.T) {
	now := time.Date(2030, 1, 1, 10, 0, 0, 0, time.UTC)
	created := OrderCreated{OrderID{"o-1"}, Amount{2400}}
	process, _, err := Start(created, func() time.Time { return now })
	if err != nil {
		t.Fatal(err)
	}
	paidEvent := PaymentCompleted{created.ID}
	view := NewProjection()
	if err := view.OnPaid(paidEvent); !errors.Is(err, ErrMissingOrder) {
		t.Fatalf("作成前の支払投影 = %v", err)
	}
	view.OnCreated(created)
	now = now.Add(29 * time.Minute)
	if got := process.OnPaid(paidEvent); !reflect.DeepEqual(got, []Command{ShipOrder{created.ID}}) {
		t.Fatalf("出荷指示 = %v", got)
	}
	now = now.Add(time.Minute)
	if got := process.Tick(); len(got) != 0 {
		t.Fatalf("支払済みの期限処理 = %v", got)
	}
	if row, _ := view.Find(created.ID); row.Paid {
		t.Fatal("投影がイベント受信前に更新された")
	}
	if err := view.OnPaid(paidEvent); err != nil {
		t.Fatal(err)
	}
	shipped := OrderShipped{created.ID}
	process.OnShipped(shipped)
	if err := view.OnShipped(shipped); err != nil {
		t.Fatal(err)
	}
	if row, ok := view.Find(created.ID); !ok || row != (Summary{created.Amount, true, true}) {
		t.Fatalf("注文サマリ = %+v, %v", row, ok)
	}
}

// TestPaymentFailureCompensatesOnlyMatchingOrder は同じ注文の決済失敗だけが在庫解放と失敗通知を起こすことを確かめる。
func TestPaymentFailureCompensatesOnlyMatchingOrder(t *testing.T) {
	id := OrderID{"o-1"}
	process, _, err := Start(OrderCreated{id, Amount{2400}}, func() time.Time { return time.Unix(0, 0) })
	if err != nil {
		t.Fatal(err)
	}
	if got := process.OnFailed(PaymentFailed{OrderID{"o-2"}}); len(got) != 0 {
		t.Fatalf("別注文の失敗に反応 = %v", got)
	}
	want := []Command{ReleaseInventory{id}, NotifyCustomerOfFailure{id}}
	if got := process.OnFailed(PaymentFailed{id}); !reflect.DeepEqual(got, want) {
		t.Fatalf("補償指示 = %v", got)
	}
	if got := process.OnFailed(PaymentFailed{id}); len(got) != 0 {
		t.Fatalf("補償指示が重複 = %v", got)
	}
}
