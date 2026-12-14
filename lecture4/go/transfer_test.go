package transfer

import (
	"errors"
	"testing"
)

func mustPost(t *testing.T, l *ledger, cmd request) result {
	t.Helper()
	outcome, err := post(l, cmd)
	if err != nil {
		t.Fatal(err)
	}
	return outcome
}

func requireLedger(t *testing.T, l *ledger, balance int64, version int) {
	t.Helper()
	got, gotVersion := l.load()
	if got.balance != balance || gotVersion != version {
		t.Fatalf("口座 %s の残高 = %d、版 = %d", got.id, got.balance, gotVersion)
	}
}

// TestRefundAfterRejectedCredit は三段階で別々に確定する送金と再試行を確かめます。
func TestRefundAfterRejectedCredit(t *testing.T) {
	source, target := NewLedger("a-1", 100, false), NewLedger("a-2", 20, true)
	current := NewTransfer("t-1", "a-1", "a-2", 30)

	debitRequest, _ := current.next()
	debited := mustPost(t, source, debitRequest)
	requireLedger(t, source, 70, 2)
	requireLedger(t, target, 20, 1)
	current = current.advance(debited)

	creditRequest, _ := current.next()
	rejected := mustPost(t, target, creditRequest)
	requireLedger(t, target, 20, 2)
	current = current.advance(rejected)
	if current.phase != awaitingRefund {
		t.Fatalf("入金拒否直後の段階 = %v", current.phase)
	}

	refundRequest, _ := current.next()
	refunded := mustPost(t, source, refundRequest)
	requireLedger(t, source, 100, 3)
	// 口座の確定後、送金を進める前に応答を失ったとします。
	if retried := mustPost(t, source, refundRequest); retried != refunded {
		t.Fatalf("返金の再試行 = %+v、初回 = %+v", retried, refunded)
	}
	requireLedger(t, source, 100, 3)
	if got := current.advance(rejected); got != current {
		t.Fatalf("入金拒否が再配信されて段階が変わった: %+v", got)
	}
	current = current.advance(refunded)
	if current.phase != failed || current.advance(refunded) != current {
		t.Fatalf("返金後の段階 = %v", current.phase)
	}

	refundRequest.amount++
	if _, err := post(source, refundRequest); !errors.Is(err, errInvalidRequest) {
		t.Fatalf("金額を変えた返金依頼 = %v", err)
	}
	requireLedger(t, source, 100, 3)
}

// TestTwoDebitsFromSameVersion は版の照合で負けた側が残高を判断し直すことを確かめます。
func TestTwoDebitsFromSameVersion(t *testing.T) {
	source := NewLedger("a-1", 100, false)
	first := request{"t-1", "a-1", debit, 30}
	second := request{"t-2", "a-1", debit, 80}
	a, version := source.load()
	stale, fresh, err := a.decide(second)
	if err != nil || !fresh || !stale.accepted {
		t.Fatalf("残高 100 での判断 = %+v、新規 = %t、エラー = %v", stale, fresh, err)
	}
	mustPost(t, source, first)
	if err := source.append(version, stale); !errors.Is(err, errConflict) {
		t.Fatalf("古い判断の追記 = %v", err)
	}
	if now := mustPost(t, source, second); now.accepted {
		t.Fatalf("残高 70 で再判断したが引き落とした: %+v", now)
	}
	requireLedger(t, source, 70, 3)
}

// TestTransferTerminalOutcomes は引き落とし拒否と入金成功の経路を確かめます。
func TestTransferTerminalOutcomes(t *testing.T) {
	for _, tc := range []struct {
		name    string
		opening int64
		want    phase
	}{
		{"残高不足", 10, failed},
		{"入金成功", 100, completed},
	} {
		t.Run(tc.name, func(t *testing.T) {
			source := NewLedger("a-1", tc.opening, false)
			target := NewLedger("a-2", 20, false)
			current := NewTransfer("t-1", "a-1", "a-2", 30)
			cmd, _ := current.next()
			current = current.advance(mustPost(t, source, cmd))
			if cmd, waiting := current.next(); waiting {
				current = current.advance(mustPost(t, target, cmd))
			}
			if _, waiting := current.next(); waiting || current.phase != tc.want {
				t.Fatalf("終了時の段階 = %v", current.phase)
			}
			if tc.want == completed {
				requireLedger(t, source, 70, 2)
				requireLedger(t, target, 50, 2)
			} else {
				requireLedger(t, source, 10, 2)
				requireLedger(t, target, 20, 1)
			}
		})
	}
}
