package reservation

import "sync"

// Bookings は一つの枠とその予約を扱い、予約履歴と枠履歴に別々に追記する。
type Bookings struct {
	mu           sync.Mutex
	capacity     int
	reservations map[string][]reservationEvent
	slot         []seatEvent
}

// NewBookings は作成済みの枠と、指定された仮予約の正本をメモリ上に用意する。
func NewBookings(capacity int, reservationIDs ...string) *Bookings {
	bookings := &Bookings{capacity: capacity, reservations: make(map[string][]reservationEvent)}
	for _, id := range reservationIDs {
		bookings.reservations[id] = []reservationEvent{requested}
	}
	return bookings
}

// Cancel は予約を一度だけ取り消す。呼び出し後も枠の確保者は別の処理が更新する。
func (b *Bookings) Cancel(id string) {
	b.mu.Lock()
	defer b.mu.Unlock()
	history := b.reservations[id]
	if decideCancellation(statusOf(history)) {
		b.reservations[id] = append(history, cancelled)
	}
}

// DeliverClaim は受付済み予約の確保指示を枠で処理する。true は今回新たに確保できたことを示す。
func (b *Bookings) DeliverClaim(id string) bool {
	b.mu.Lock()
	defer b.mu.Unlock()
	if !decideClaim(b.capacity, b.seats(), id) {
		return false
	}
	b.slot = append(b.slot, seatEvent{id, held})
	return true
}

// DeliverClaimed は確保成功を予約へ伝え、取消済みなら席を返す。
func (b *Bookings) DeliverClaimed(id string) {
	b.mu.Lock()
	history := b.reservations[id]
	accept, release := resolveClaim(statusOf(history))
	if accept {
		b.reservations[id] = append(history, accepted)
	}
	b.mu.Unlock()

	if release {
		b.DeliverCancellation(id)
	}
}

// DeliverCancellation は確定済みの取消を枠へ伝え、その予約の席を一度だけ閉じる。
func (b *Bookings) DeliverCancellation(id string) {
	b.mu.Lock()
	defer b.mu.Unlock()
	if event, changed := decideClose(b.seats(), id); changed {
		b.slot = append(b.slot, event)
	}
}

func (b *Bookings) seats() map[string]seatAction {
	seats := make(map[string]seatAction)
	for _, event := range b.slot {
		seats[event.reservationID] = event.action
	}
	return seats
}

func statusOf(history []reservationEvent) reservationEvent {
	if len(history) == 0 {
		return 0
	}
	return history[len(history)-1]
}
