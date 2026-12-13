package chapter07

import (
	"slices"
	"testing"
	"time"
)

// TestTraceAcrossAggregateBoundary は集約単位と相関 ID 単位では履歴の範囲が変わり、追跡投影を再構築できることを確かめる。
func TestTraceAcrossAggregateBoundary(t *testing.T) {
	at := time.Date(2030, time.March, 1, 10, 0, 0, 0, time.UTC)
	id := ProcessID("pay-7")
	events := []Message{
		{ID: "e-1", OccurredAt: at, AggregateID: id, Payment: id, Correlation: id, Kind: Accepted, Method: Credit},
		{ID: "e-2", OccurredAt: at.Add(time.Second), Payment: id, Correlation: id, Kind: CreditAccepted},
		{ID: "e-3", OccurredAt: at.Add(2 * time.Second), AggregateID: id, Payment: id, Correlation: id, Kind: Completed},
		{ID: "e-4", OccurredAt: at.Add(3 * time.Second), Payment: id, Correlation: id, Kind: Notified},
	}

	var log EventLog
	p := NewTracker()
	saga := NewSaga()
	want := []CommandKind{ExecuteCreditPayment, CompletePayment, NotifyCompletion}
	for i, message := range events {
		log.Append(message)
		command, ok := saga.On(message)
		if i < len(want) {
			if !ok || command != (Command{Payment: id, Correlation: id, Kind: want[i]}) {
				t.Fatalf("イベント %s のコマンド = %v, %v", message.ID, command, ok)
			}
		} else if ok || saga.Active(id) {
			t.Fatal("通知後に進行を終了する")
		}
		if i == 0 {
			p.CatchUp(&log)
		}
	}
	if view, _ := p.Get(id); view.Status != Accepted {
		t.Fatalf("投影を進める前 = %v", view)
	}
	if got := log.ReadAggregate(id); !slices.Equal(got, []Message{events[0], events[2]}) {
		t.Fatalf("単一集約のイベント = %v", got)
	}
	if got := log.ScanProcess(id); !slices.Equal(got, events) {
		t.Fatalf("相関 ID で見つけたイベント = %v", got)
	}
	p.CatchUp(&log)
	p.Consume(events[1])
	assertView(t, p, id, events)
	rebuilt := NewTracker()
	rebuilt.CatchUp(&log)
	assertView(t, rebuilt, id, events)
}

// TestMissingCorrelationLeavesGap は相関 ID を失った事実でもサーガは進み、相関で読む履歴には欠落することを確かめる。
func TestMissingCorrelationLeavesGap(t *testing.T) {
	id := ProcessID("pay-7")
	first := Message{ID: "e-1", AggregateID: id, Payment: id, Correlation: id, Kind: Accepted, Method: Credit}
	missing := Message{ID: "e-2", Payment: id, Kind: CreditAccepted}
	saga := NewSaga()
	saga.On(first)
	if command, ok := saga.On(missing); !ok || command.Kind != CompletePayment {
		t.Fatalf("ペイロードで進行を結び付けた結果 = %v, %v", command, ok)
	}
	var log EventLog
	log.Append(first, missing)
	projection := NewTracker()
	projection.CatchUp(&log)
	view, ok := projection.Get(id)
	if !ok || view.Status != Accepted || !slices.Equal(view.History, []Message{first}) {
		t.Fatalf("相関が切れたときの投影 = %v", view)
	}
	if got := log.ScanProcess(id); !slices.Equal(got, []Message{first}) {
		t.Fatalf("相関が切れたときの直接照会 = %v", got)
	}
}

// TestSagaCancelsOnlyRejectedPayment はカード拒否で対象の支払いだけが終了し、再配信や別手段の事実で進まないことを確かめる。
func TestSagaCancelsOnlyRejectedPayment(t *testing.T) {
	saga := NewSaga()
	saga.On(Message{Payment: "pay-7", Kind: Accepted, Method: Credit})
	if command, ok := saga.On(Message{Payment: "pay-8", Kind: Accepted, Method: Bank}); !ok || command.Kind != RequestBankTransfer {
		t.Fatalf("振込分岐 = %v, %v", command, ok)
	}
	message := Message{Payment: "pay-7", Correlation: "pay-7", Kind: CreditRejected}
	if command, ok := saga.On(message); !ok || command.Kind != CancelPayment || command.Payment != "pay-7" {
		t.Fatalf("取消コマンド = %v, %v", command, ok)
	}
	if _, ok := saga.On(message); ok || saga.Active("pay-7") || !saga.Active("pay-8") {
		t.Fatal("拒否した支払いだけを終了する")
	}
	if _, ok := saga.On(Message{Payment: "pay-7", Kind: Accepted, Method: Credit}); ok {
		t.Fatal("受付が再配信されても終了済みの支払いを再開しない")
	}
	if _, ok := saga.On(Message{Payment: "pay-8", Kind: CreditAccepted}); ok {
		t.Fatal("クレジット承認で振込を完了しない")
	}
}

func assertView(t *testing.T, p *Tracker, id ProcessID, want []Message) {
	t.Helper()
	if view, ok := p.Get(id); !ok || view.Status != Completed || !slices.Equal(view.History, want) {
		t.Fatalf("追跡ビュー = %v, %v", view, ok)
	}
}
