package payment

import (
	"context"
	"errors"
	"slices"
	"testing"
)

// TestRetryAfterProviderCommits は応答消失後に同じ支払い ID を使う場合と新しくする場合を比べる。
func TestRetryAfterProviderCommits(t *testing.T) {
	request := chargeRequest{id: "pay-1", amount: 1200}
	for _, scenario := range []struct {
		name    string
		retryID paymentID
		want    yen
	}{
		{"同じ支払い ID で再試行", request.id, 1200},
		{"新しい支払い ID で再申込", "pay-2", 2400},
	} {
		t.Run(scenario.name, func(t *testing.T) {
			captured := map[paymentID]yen{}
			var calls []chargeRequest
			var total yen
			provider := func(_ context.Context, req chargeRequest) (chargeOutcome, error) {
				calls = append(calls, req)
				if amount, exists := captured[req.id]; exists {
					if amount != req.amount {
						return 0, errDifferentPayment
					}
					return approved, nil
				}
				captured[req.id] = req.amount
				total += req.amount
				if len(calls) == 1 {
					return 0, context.DeadlineExceeded
				}
				return approved, nil
			}
			service := NewPayments(provider)

			if err := service.accept(request); err != nil {
				t.Fatal(err)
			}
			if err := service.attempt(t.Context(), request.id); !errors.Is(err, context.DeadlineExceeded) {
				t.Fatalf("最初の結果 = %v", err)
			}
			if got, ok := service.query(request.id); !ok || got != awaitingResult || captured[request.id] != 1200 {
				t.Fatalf("応答消失後の照会 = %v/%v、請求 = %v", got, ok, captured)
			}
			if _, ok := service.query("missing"); ok {
				t.Fatal("未受付の支払いが照会で見つかった")
			}
			if err := service.accept(chargeRequest{id: request.id, amount: 1300}); !errors.Is(err, errDifferentPayment) {
				t.Fatalf("同じ ID での金額変更 = %v", err)
			}
			retry := chargeRequest{id: scenario.retryID, amount: request.amount}
			if err := service.accept(retry); err != nil {
				t.Fatal(err)
			}
			for range 2 {
				if err := service.attempt(t.Context(), retry.id); err != nil {
					t.Fatal(err)
				}
			}
			if got, ok := service.query(retry.id); !ok || got != paid {
				t.Fatalf("再試行後の照会 = %v/%v", got, ok)
			}
			if total != scenario.want || !slices.Equal(calls, []chargeRequest{request, retry}) {
				t.Fatalf("引落額 = %d、呼び出し = %v", total, calls)
			}
		})
	}
}

// TestConfirmedDeclineIsTerminal は確定した拒否を再試行しないことを確かめる。
func TestConfirmedDeclineIsTerminal(t *testing.T) {
	calls := 0
	provider := func(context.Context, chargeRequest) (chargeOutcome, error) {
		calls++
		return declined, nil
	}
	service := NewPayments(provider)
	request := chargeRequest{id: "pay-1", amount: 1200}
	if err := service.accept(request); err != nil {
		t.Fatal(err)
	}
	for range 2 {
		if err := service.attempt(t.Context(), request.id); err != nil {
			t.Fatal(err)
		}
	}
	if got, ok := service.query(request.id); !ok || got != rejected || calls != 1 {
		t.Fatalf("照会 = %v/%v、呼び出し = %d", got, ok, calls)
	}
}
