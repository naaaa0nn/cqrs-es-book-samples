package booking

// CurrentRow は状態保存の独自例。公式の予約集約のイベントソーシングと比較するため、現在行と監査記録を持つ。
type CurrentRow struct {
	status  Status
	version Version
	audit   []reservationEvent
}

// Cancel は状態保存の独自例で、期待版を照合して現在行を更新し、取消の監査記録を足す。
func (r *CurrentRow) Cancel(expected Version) error {
	if r.version != expected {
		return ErrConflict
	}
	if r.status == cancelled {
		return ErrAlreadyCancelled
	}
	if r.status != approved {
		return ErrTransition
	}
	r.status = cancelled
	r.version++
	r.audit = append(r.audit, reservationCancelled{})
	return nil
}

// RestoreStatus は状態保存の独自例で、現在行の値から集約の状態を読み戻す。
func (r CurrentRow) RestoreStatus() Status {
	return r.status
}
