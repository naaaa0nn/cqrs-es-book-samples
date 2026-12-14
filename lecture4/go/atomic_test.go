package transfer

import "testing"

// TestSettleTogether は入金可否で両口座の残高と版がどう変わるかを比べます。
func TestSettleTogether(t *testing.T) {
	for _, tc := range []struct {
		name         string
		targetClosed bool
		wantSource   int64
		wantTarget   int64
		wantVersion  int
	}{
		{"両方を確定", false, 70, 50, 2},
		{"入金拒否で両方とも保存前", true, 100, 20, 1},
	} {
		t.Run(tc.name, func(t *testing.T) {
			source, target := NewLedger("a-1", 100, false), NewLedger("a-2", 20, tc.targetClosed)
			request := NewTransfer("t-1", "a-1", "a-2", 30)
			for attempt := 1; attempt <= 2; attempt++ {
				ok, err := settleTogether(source, target, request)
				if err != nil || ok != !tc.targetClosed {
					t.Fatalf("%d 回目の一括確定 = %t、エラー = %v", attempt, ok, err)
				}
				requireLedger(t, source, tc.wantSource, tc.wantVersion)
				requireLedger(t, target, tc.wantTarget, tc.wantVersion)
			}
		})
	}
}
