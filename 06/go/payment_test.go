package chapter06

import (
	"context"
	"errors"
	"slices"
	"testing"
)

type provider struct {
	decision  CreditDecision
	reference TransferReference
	err       error
	requests  []Request
}

// Charge はクレジットの依頼を記録し、指定された業務結果または通信失敗を返す。
func (p *provider) Charge(_ context.Context, request Request) (CreditDecision, error) {
	p.requests = append(p.requests, request)
	return p.decision, p.err
}

// RequestTransfer は銀行への依頼を記録し、指定された受付番号または通信失敗を返す。
func (p *provider) RequestTransfer(_ context.Context, request Request) (TransferReference, error) {
	p.requests = append(p.requests, request)
	return p.reference, p.err
}

// TestCreditOutcome は業務上の拒否と通信失敗を区別し、成立した場合だけ完了と通知へ進み、再投影では外部処理が動かないことを確かめる。
func TestCreditOutcome(t *testing.T) {
	for _, tt := range []struct {
		name     string
		decision CreditDecision
		err      error
		event    EventKind
		status   Status
	}{
		{"成立", Approved, nil, CreditAccepted, Completed},
		{"拒否", Declined, nil, CreditRejected, Rejected},
		{"通信失敗", CreditDecision{}, errors.New("timeout"), CreditCallFailed, Uncertain},
	} {
		t.Run(tt.name, func(t *testing.T) {
			ctx := t.Context()
			api := &provider{decision: tt.decision, err: tt.err}
			var notifications []ProcessID
			w := NewWorkflow(api, api, func(_ context.Context, id ProcessID) error {
				notifications = append(notifications, id)
				return nil
			})
			request := Request{ID: "pay-1", Account: "a-1", Amount: 1200, Method: Credit}
			if err := w.Start(request); err != nil {
				t.Fatal(err)
			}
			p := NewStatusProjection()
			if _, ok := p.Poll(request.ID); ok || len(api.requests) != 0 {
				t.Fatal("受付直後は外部呼び出しも投影も進んでいない")
			}
			p.CatchUp(w)
			assertStatus(t, p, request.ID, Pending)
			if err := w.Advance(ctx, request.ID); err != nil {
				t.Fatal(err)
			}
			want := []EventKind{PaymentAccepted, tt.event}
			if tt.event == CreditAccepted {
				if err := w.Advance(ctx, request.ID); err != nil {
					t.Fatal(err)
				}
				p.CatchUp(w)
				assertStatus(t, p, request.ID, Completed)
				rebuilt := NewStatusProjection()
				rebuilt.CatchUp(w)
				assertStatus(t, rebuilt, request.ID, Completed)
				if len(api.requests) != 1 || len(notifications) != 0 {
					t.Fatal("投影を再構築する間は決済と通知を実行しない")
				}
				if err := w.Advance(ctx, request.ID); err != nil {
					t.Fatal(err)
				}
				want = append(want, PaymentCompleted, CompletionNotified)
			}
			if err := w.Advance(ctx, request.ID); !errors.Is(err, ErrInvalidStep) {
				t.Fatalf("終端から進めた結果 = %v", err)
			}
			assertKinds(t, w, request.ID, want...)
			if !slices.Equal(api.requests, []Request{request}) {
				t.Fatalf("外部への依頼 = %v", api.requests)
			}
			if (tt.event == CreditAccepted && !slices.Equal(notifications, []ProcessID{request.ID})) ||
				(tt.event != CreditAccepted && len(notifications) != 0) {
				t.Fatalf("通知先 = %v", notifications)
			}
			p.CatchUp(w)
			assertStatus(t, p, request.ID, tt.status)
		})
	}
}

// TestBankTransfer は依頼受付と着金が別の事実で、同じ受付番号の着金後に完了できることを確かめる。
func TestBankTransfer(t *testing.T) {
	for _, tt := range []struct {
		name string
		err  error
	}{
		{"入金待ちから完了", nil},
		{"振込依頼の通信失敗", errors.New("connection lost")},
	} {
		t.Run(tt.name, func(t *testing.T) {
			api := &provider{reference: "bank-7", err: tt.err}
			w := NewWorkflow(api, api, func(context.Context, ProcessID) error { return nil })
			id := ProcessID("pay-2")
			if err := w.Start(Request{ID: id, Account: "a-1", Amount: 1200, Method: Bank}); err != nil {
				t.Fatal(err)
			}
			if err := w.Advance(t.Context(), id); err != nil {
				t.Fatal(err)
			}
			p := NewStatusProjection()
			p.CatchUp(w)
			if tt.err != nil {
				assertKinds(t, w, id, PaymentAccepted, BankTransferFailed)
				assertStatus(t, p, id, Uncertain)
				return
			}
			assertStatus(t, p, id, AwaitingBank)
			if err := w.Advance(t.Context(), id); !errors.Is(err, ErrInvalidStep) {
				t.Fatalf("入金前の完了処理 = %v", err)
			}
			if err := w.DetectTransfer(id, "bank-8"); !errors.Is(err, ErrInvalidStep) {
				t.Fatalf("別の受付番号での入金確認 = %v", err)
			}
			if err := w.DetectTransfer(id, "bank-7"); err != nil {
				t.Fatal(err)
			}
			if err := w.Advance(t.Context(), id); err != nil {
				t.Fatal(err)
			}
			assertStatus(t, p, id, AwaitingBank)
			p.CatchUp(w)
			assertStatus(t, p, id, Completed)
			assertKinds(t, w, id, PaymentAccepted, BankTransferAsked, BankTransferDetected, PaymentCompleted)
		})
	}
}

func assertStatus(t *testing.T, p *StatusProjection, id ProcessID, want Status) {
	t.Helper()
	if got, ok := p.Poll(id); !ok || got != want {
		t.Fatalf("照会 %s = %v, %v want %v", id, got, ok, want)
	}
}

func assertKinds(t *testing.T, w *Workflow, id ProcessID, want ...EventKind) {
	t.Helper()
	var got []EventKind
	for _, event := range w.Events(id) {
		got = append(got, event.Kind)
	}
	if !slices.Equal(got, want) {
		t.Fatalf("イベント列 = %v, want %v", got, want)
	}
}
