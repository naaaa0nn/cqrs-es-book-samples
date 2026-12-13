package chapter06

import "context"

// CreditAPI は成立・拒否を応答で、通信などの技術的な失敗を error で返す。
type CreditAPI interface {
	Charge(context.Context, Request) (CreditDecision, error)
}
