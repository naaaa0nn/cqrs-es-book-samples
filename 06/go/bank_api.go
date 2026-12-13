package chapter06

import "context"

// BankAPI は振込依頼の受付番号を返す。入金確認は別経路で受ける。
type BankAPI interface {
	RequestTransfer(context.Context, Request) (TransferReference, error)
}
