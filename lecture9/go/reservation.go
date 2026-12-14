package reservation

type reservationEvent uint8

const (
	requested reservationEvent = iota + 1
	accepted
	cancelled
)

// decideCancellation は受付済みまたは受理済みの予約に取消を一度だけ許す。
func decideCancellation(status reservationEvent) bool {
	return status == requested || status == accepted
}

// resolveClaim は確保の成功で受理できるか、席を返す必要があるかを決める。
func resolveClaim(status reservationEvent) (accept, release bool) {
	return status == requested, status == cancelled
}

type seatEvent struct {
	reservationID string
	action        seatAction
}

type seatAction uint8

const (
	held seatAction = iota + 1
	closed
)

// decideClaim は定員と、その予約がすでに確保・解放されたかを照合する。
func decideClaim(capacity int, seats map[string]seatAction, id string) bool {
	if seats[id] != 0 {
		return false
	}
	occupied := 0
	for _, action := range seats {
		if action == held {
			occupied++
		}
	}
	return occupied < capacity
}

// decideClose は到着済みの確保を解放し、未到着の確保も以後は受け付けなくする。
func decideClose(seats map[string]seatAction, id string) (seatEvent, bool) {
	return seatEvent{id, closed}, seats[id] != closed
}
