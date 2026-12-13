package booking

type Bookings struct {
	reservations *StreamStore[ReservationID, reservationEvent]
	slots        *StreamStore[SlotID, slotEvent]
}

func NewBookings() *Bookings {
	return &Bookings{
		reservations: newStreamStore[ReservationID, reservationEvent](),
		slots:        newStreamStore[SlotID, slotEvent](),
	}
}

func (b *Bookings) CreateSlot(id SlotID, capacity Capacity) error {
	if id.value == "" || capacity.seats <= 0 {
		return ErrInvalidSlot
	}
	return b.slots.Append(id, 0, []slotEvent{slotCreated{capacity}})
}

func (b *Bookings) Request(id ReservationID, slot SlotID, organizer Organizer) error {
	booking, err := Request(id, slot, organizer)
	if err != nil {
		return err
	}
	return b.reservations.Append(id, 0, booking.pending)
}

func (b *Bookings) Cancel(id ReservationID) error {
	return b.change(id, (*Reservation).Cancel)
}

func (b *Bookings) Approve(id ReservationID) error {
	return b.change(id, (*Reservation).Approve)
}

func (b *Bookings) Reject(id ReservationID) error {
	return b.change(id, (*Reservation).Reject)
}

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

type ClaimResult struct {
	id      ReservationID
	outcome claimOutcome
}

// Claim は予約枠側だけを変更し、予約側に返す結果を返す。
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

// ResolveClaim は予約を進め、取消が先に成立していれば確保を補償する。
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

// ReleaseClosed は取消・却下に反応して枠を返す。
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

func (b *Bookings) release(id SlotID, reservation ReservationID) error {
	history, version := b.slots.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	slot := restoreSlot(history)
	slot.Release(reservation)
	return b.slots.Append(id, version, slot.pending)
}

type ReservationView struct {
	Organizer Organizer
	Status    Status
}

type Projection struct {
	reservations map[ReservationID]ReservationView
	remaining    map[SlotID]Capacity
}

func NewProjection() *Projection {
	return &Projection{
		reservations: make(map[ReservationID]ReservationView),
		remaining:    make(map[SlotID]Capacity),
	}
}

func (p *Projection) RefreshReservation(b *Bookings, id ReservationID) error {
	history, _ := b.reservations.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	p.reservations[id] = ReservationView{history[0].(requested).organizer, Rehydrate(history).status}
	return nil
}

func (p *Projection) RefreshSlot(b *Bookings, id SlotID) error {
	history, _ := b.slots.Load(id)
	if len(history) == 0 {
		return ErrNotFound
	}
	slot := restoreSlot(history)
	p.remaining[id] = Capacity{slot.capacity.seats - len(slot.holders)}
	return nil
}
