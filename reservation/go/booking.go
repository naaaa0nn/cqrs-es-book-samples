package booking

// Bookings は公式の予約・枠アダプタへのコマンド配送と結果の連携を明示的に進めるユースケース。
type Bookings struct {
	reservations *StreamStore[ReservationID, reservationEvent]
	slots        *StreamStore[SlotID, slotEvent]
}

// NewBookings は公式のイベントストアに相当する予約・枠それぞれの履歴を用意する。
func NewBookings() *Bookings {
	return &Bookings{
		reservations: newStreamStore[ReservationID, reservationEvent](),
		slots:        newStreamStore[SlotID, slotEvent](),
	}
}

// CreateSlot は公式 ReservationSlotAggregateAdapter の作成コマンドに当たり、枠の最初の事実を保存する。
func (b *Bookings) CreateSlot(id SlotID, capacity Capacity) error {
	if id.value == "" || capacity.seats <= 0 {
		return ErrInvalidSlot
	}
	return b.slots.Append(id, 0, []slotEvent{slotCreated{capacity}})
}

// Request は公式 ReservationAggregateAdapter の作成コマンドに当たり、申込の事実を予約履歴の先頭に保存する。
func (b *Bookings) Request(id ReservationID, slot SlotID, organizer Organizer) error {
	booking, err := Request(id, slot, organizer)
	if err != nil {
		return err
	}
	return b.reservations.Append(id, 0, booking.pending)
}

// Cancel は公式 ReservationAggregateAdapter.handle(CancelReservationCommand) に当たり、取消判断を集約に任せて保存する。
func (b *Bookings) Cancel(id ReservationID) error {
	return b.change(id, (*Reservation).Cancel)
}

// Approve は公式 ReservationAggregateAdapter.handle(ApproveReservationCommand) に当たり、判断で得た承認を保存する。
func (b *Bookings) Approve(id ReservationID) error {
	return b.change(id, (*Reservation).Approve)
}

// Reject は公式 ReservationAggregateAdapter.handle(RejectReservationCommand) に当たり、判断で得た却下を保存する。
func (b *Bookings) Reject(id ReservationID) error {
	return b.change(id, (*Reservation).Reject)
}

// change は Axon の集約リポジトリと作業単位が担う復元・コマンド実行・版つきの保存を明示する。
func (b *Bookings) change(id ReservationID, command func(*Reservation) error) error {
	history, version := b.reservations.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	booking := Rehydrate(history)
	if err := command(booking); err != nil {
		return err
	}
	return b.reservations.Append(id, version, booking.pending)
}

// ClaimResult は公式 SlotClaimSaga が扱う SlotClaimedEvent または SlotClaimFailedEvent に相当する枠確保の結果。
type ClaimResult struct {
	id      ReservationID
	outcome claimOutcome
}

// Claim は公式 SlotClaimSaga.on(ReservationRequestedEvent) の枠確保指示に当たり、枠側の事実を保存して結果を返す。
func (b *Bookings) Claim(id ReservationID) (ClaimResult, error) {
	history, _ := b.reservations.Load(id)
	if len(history) == 0 {
		return ClaimResult{}, ErrNotFound
	}
	booking := Rehydrate(history)
	if booking.status != tentative {
		return ClaimResult{}, ErrTransition
	}
	slotHistory, version := b.slots.Load(booking.slot)
	if len(slotHistory) == 0 {
		return ClaimResult{}, ErrNotFound
	}
	slot := restoreSlot(slotHistory)
	outcome := slot.Claim(id)
	if err := b.slots.Append(booking.slot, version, slot.pending); err != nil {
		return ClaimResult{}, err
	}
	return ClaimResult{id, outcome}, nil
}

// ResolveClaim は公式 SlotClaimSaga.on の確保・失敗の経路に当たり、予約を進めるか、先行した取消を検知して席を返す。
func (b *Bookings) ResolveClaim(result ClaimResult) error {
	return b.change(result.id, func(booking *Reservation) error {
		if booking.status == cancelled && result.outcome == claimed {
			return b.release(booking.slot, result.id)
		}
		if booking.status != tentative {
			return nil
		}
		switch result.outcome {
		case claimed:
			booking.raise(slotAccepted{})
		case full:
			booking.raise(slotUnavailable{})
		default:
			return ErrTransition
		}
		return nil
	})
}

// ReleaseClosed は公式 ReservationCancellationHandler.on に当たり、取消・却下に反応して席を返す。
func (b *Bookings) ReleaseClosed(id ReservationID) error {
	history, _ := b.reservations.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	booking := Rehydrate(history)
	if booking.status != cancelled && booking.status != rejected {
		return ErrTransition
	}
	return b.release(booking.slot, id)
}

// release は公式 ReservationSlotAggregateAdapter.handle(ReleaseSlotCommand) に当たり、枠を復元して解放の判断と追記を行う。
func (b *Bookings) release(id SlotID, reservation ReservationID) error {
	history, version := b.slots.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	slot := restoreSlot(history)
	slot.Release(reservation)
	return b.slots.Append(id, version, slot.pending)
}

// ReservationView は公式 ReservationView に当たり、予約一覧の表示に必要な主催者と状態を持つ。
type ReservationView struct {
	Organizer Organizer
	Status    Status
}

// Projection は公式 ReservationProjection に当たり、確定した事実から照会用の値を作る。
type Projection struct {
	reservations map[ReservationID]ReservationView
	remaining    map[SlotID]Capacity
}

// NewProjection は公式 ReservationProjection が使う予約一覧と残席の照会ストアを用意する。
func NewProjection() *Projection {
	return &Projection{
		reservations: make(map[ReservationID]ReservationView),
		remaining:    make(map[SlotID]Capacity),
	}
}

// RefreshReservation は公式 ReservationProjection.on の予約側更新に当たり、現在の予約状態を履歴から一覧に写す。
func (p *Projection) RefreshReservation(b *Bookings, id ReservationID) error {
	history, _ := b.reservations.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	p.reservations[id] = ReservationView{history[0].(requested).organizer, Rehydrate(history).status}
	return nil
}

// RefreshSlot は公式 ReservationProjection.on の枠側更新に当たり、定員と確保者を履歴から求めて空きを表示する。
func (p *Projection) RefreshSlot(b *Bookings, id SlotID) error {
	history, _ := b.slots.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	slot := restoreSlot(history)
	p.remaining[id] = Capacity{slot.capacity.seats - len(slot.holders)}
	return nil
}
