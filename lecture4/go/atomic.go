package transfer

// settleTogether は両方の口座をロックし、双方が許可した場合だけ一緒に追記します。
func settleTogether(source, target *ledger, t transfer) (bool, error) {
	if source.id == target.id || source.id != t.source || target.id != t.target {
		return false, errInvalidRequest
	}
	// 逆向きの送金も、口座 ID 順にロックします。
	first, second := source, target
	if first.id > second.id {
		first, second = second, first
	}
	first.mu.Lock()
	defer first.mu.Unlock()
	second.mu.Lock()
	defer second.mu.Unlock()

	withdrawal, debitNew, err := source.restore().decide(request{t.id, source.id, debit, t.amount})
	if err != nil || !withdrawal.accepted {
		return false, err
	}
	deposit, creditNew, err := target.restore().decide(request{t.id, target.id, credit, t.amount})
	if err != nil || !deposit.accepted {
		return false, err
	}
	if debitNew != creditNew {
		return false, errInvalidRequest
	}
	if debitNew {
		source.history = append(source.history, withdrawal)
		target.history = append(target.history, deposit)
	}
	return true, nil
}
