package booking

// follow は成立した事実から次に必要な依頼を選びます。
func follow(event fact) (command, bool) {
	var next action
	switch event.kind {
	case requested:
		next = claim
	case claimed:
		next = recordClaim
	case full:
		next = recordFailure
	case cancelled:
		next = release
	default:
		return command{}, false
	}
	return command{next, event.bookingID, event.slotID}, true
}

type view struct {
	remaining int
	bookings  map[string]string
}

// NewView は残席 1 で予約行のない読み取りモデルを作ります。
func NewView() view {
	return view{remaining: 1, bookings: make(map[string]string)}
}

func (v *view) apply(event fact) {
	switch event.kind {
	case claimed:
		v.remaining = 0
	case released:
		v.remaining = 1
	case requested:
		v.bookings[event.bookingID] = "仮予約"
	case accepted:
		v.bookings[event.bookingID] = "枠確保済み"
	case failed:
		v.bookings[event.bookingID] = "不成立"
	case approved:
		v.bookings[event.bookingID] = "承認済み"
	case cancelled:
		v.bookings[event.bookingID] = "取消済み"
	}
}
