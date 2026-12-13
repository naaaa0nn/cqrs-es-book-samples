package chapter04

import "errors"

// AccountID は引き落としまたは入金の宛先となる口座の識別子。公式の AccountId に対応する。
type AccountID string

// TransferID は両口座の操作を一つの送金へ結び付ける識別子。公式の TransferId に対応する。
type TransferID string

// Yen は円単位の金額。公式の Money の模型で、送金額には正の値を使う。
type Yen int64

// TransferStage は送金ごとに記録する事実の種類。
// 公式の TransferRegisteredEvent や AccountDebitedEvent、AccountRefundedEvent などに対応する。
type TransferStage struct{ name string }

var (
	registered   = TransferStage{"registered"}
	debited      = TransferStage{"debited"}
	creditFailed = TransferStage{"credit_failed"}
	refunded     = TransferStage{"refunded"}
	debitFailed  = TransferStage{"debit_failed"}
	credited     = TransferStage{"credited"}
	completed    = TransferStage{"completed"}
	failed       = TransferStage{"failed"}
)

// Account は一口座の現在状態。残高を持つ公式の Account に対応し、閉鎖は入金失敗を試す独自条件。
type Account struct {
	Balance Yen
	Closed  bool
}

// Transfer は一件の送金の依頼内容。公式の TransferRegisteredEvent がサーガに渡す情報に対応する。
type Transfer struct {
	ID     TransferID
	From   AccountID
	To     AccountID
	Amount Yen
}

// TransferEvent は送金 ID にひも付く一手の事実。公式の TransferProcessingSaga が受け取る個別イベントを簡略化した型。
type TransferEvent struct {
	ID    TransferID
	Stage TransferStage
}

// TransferBook は口座の現在状態と送金の履歴を扱う単一ワーカーの模型。公式の Transfer と TransferProcessingSaga の進行を一手ずつ進める。
type TransferBook struct {
	accounts  map[AccountID]Account
	transfers map[TransferID]Transfer
	journal   map[TransferID][]TransferEvent
}

// NewTransferBook は公式の AccountRepository が扱う口座の現在状態を、閉鎖条件も含めてメモリに準備する。
func NewTransferBook(accounts map[AccountID]Account) *TransferBook {
	book := &TransferBook{
		accounts:  make(map[AccountID]Account),
		transfers: make(map[TransferID]Transfer),
		journal:   make(map[TransferID][]TransferEvent),
	}
	for id, account := range accounts {
		book.accounts[id] = account
	}
	return book
}

// Register は送金を受け付け、進行の起点を記録する。公式の Transfer が作る TransferRegisteredEvent に対応する。
func (b *TransferBook) Register(t Transfer) error {
	if t.ID == "" || t.From == t.To || t.Amount <= 0 {
		return errors.New("送金の指定が不正")
	}
	if _, exists := b.transfers[t.ID]; exists {
		return errors.New("送金は登録済み")
	}
	b.transfers[t.ID] = t
	b.record(t.ID, registered)
	return nil
}

// record は次の判断が参照できるよう送金 ID ごとの履歴へ事実を追記する。公式で Transfer と Account が発生させる別々の事実を同じ列に置く。
func (b *TransferBook) record(id TransferID, stage TransferStage) {
	b.journal[id] = append(b.journal[id], TransferEvent{ID: id, Stage: stage})
}

// Step は直前の事実に対応する次の操作を一つ行い、口座を変更する場合は片方だけを更新する。
// 公式の TransferProcessingSaga.on に相当し、模型では Account の判断と反映まで同じ呼び出しで行う。
func (b *TransferBook) Step(id TransferID) (bool, error) {
	t, ok := b.transfers[id]
	if !ok {
		return false, errors.New("未登録の送金")
	}
	last := b.journal[id][len(b.journal[id])-1].Stage
	switch last {
	case registered:
		source, exists := b.accounts[t.From]
		if !exists || source.Closed || source.Balance < t.Amount {
			b.record(id, debitFailed)
			return true, nil
		}
		source.Balance -= t.Amount
		b.accounts[t.From] = source
		b.record(id, debited)
	case debited:
		target, exists := b.accounts[t.To]
		if !exists || target.Closed {
			b.record(id, creditFailed)
			return true, nil
		}
		target.Balance += t.Amount
		b.accounts[t.To] = target
		b.record(id, credited)
	case creditFailed:
		source := b.accounts[t.From]
		source.Balance += t.Amount
		b.accounts[t.From] = source
		b.record(id, refunded)
	case credited:
		b.record(id, completed)
	case debitFailed, refunded:
		b.record(id, failed)
	case completed, failed:
		return false, nil
	}
	return true, nil
}

// Balance は現時点で確定した一口座の残高を返す。公式の Account.balance に対応する。
func (b *TransferBook) Balance(id AccountID) Yen { return b.accounts[id].Balance }

// Events は送金 ID で関連づけた事実の列を返す。公式の TransferProcessingSaga.on が transferId で受け取る事実を一緒に確認できる。
func (b *TransferBook) Events(id TransferID) []TransferEvent {
	return append([]TransferEvent(nil), b.journal[id]...)
}
