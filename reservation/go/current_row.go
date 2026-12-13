package booking

// CurrentRow は状態保存方式の比較用。現在行と監査記録を一緒に更新する。
type CurrentRow struct {
	status  Status
	version Version
	audit   []reservationEvent
}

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

func (r CurrentRow) RestoreStatus() Status {
	return r.status
}
