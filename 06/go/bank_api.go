package chapter06

import "context"

// BankAPI は振込依頼の受付番号を返す。入金確認は別経路で受ける。公式の BankTransferService が使う BankTransferApi.requestTransfer に対応する。
type BankAPI interface {
	RequestTransfer(context.Context, Request) (TransferReference, error)
}
