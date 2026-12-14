package projection

// どのイベントも、残席に与える差分だけを表す。
type seatAvailabilityEvent struct{ seatChange int }

// remaining と position は、同じ確定時点の残席と処理位置を表す。
type checkpoint struct {
	remaining int
	position  int
}

func (saved checkpoint) apply(event seatAvailabilityEvent) checkpoint {
	saved.remaining += event.seatChange
	saved.position++
	return saved
}

// この例の履歴は全体位置 1 から欠番なく並ぶ。処理位置は次に読む添字に等しい。
// commit は残席と処理位置を一緒に確定する。失敗時はどちらも進めない。
func catchUp(history []seatAvailabilityEvent, saved checkpoint, commit func(checkpoint) error) error {
	for _, event := range history[saved.position:] {
		next := saved.apply(event)
		if err := commit(next); err != nil {
			return err
		}
		saved = next
	}
	return nil
}
