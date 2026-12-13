package chapter04

import "errors"

type AccountID string
type TransferID string

// Yen は円単位の金額。Register は正の送金額を要求する。
type Yen int64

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

type Account struct {
	Balance Yen
	Closed  bool
}

type Transfer struct {
	ID     TransferID
	From   AccountID
	To     AccountID
	Amount Yen
}

type TransferEvent struct {
	ID    TransferID
	Stage TransferStage
}

// TransferBook は一手ずつイベントを受け渡す、単一ワーカーの模型。
type TransferBook struct {
	accounts  map[AccountID]Account
	transfers map[TransferID]Transfer
	journal   map[TransferID][]TransferEvent
}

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

func (b *TransferBook) record(id TransferID, stage TransferStage) {
	b.journal[id] = append(b.journal[id], TransferEvent{ID: id, Stage: stage})
}

// Step は直前の事実に対応する次のコマンドを一つ実行する。
// 口座を変更する一手では、片方の口座だけを更新する。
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

func (b *TransferBook) Balance(id AccountID) Yen { return b.accounts[id].Balance }

func (b *TransferBook) Events(id TransferID) []TransferEvent {
	return append([]TransferEvent(nil), b.journal[id]...)
}
