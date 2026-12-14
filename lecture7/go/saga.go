package checkout

type paymentID string
type messageID string
type reservationID string
type authorizationID string

type factKind uint8

const (
	checkoutStarted factKind = iota + 1
	cardDeclined
	reservationReleased
)

type fact struct {
	id            messageID
	parent        messageID
	payment       paymentID
	authorization authorizationID
	reservation   reservationID
	kind          factKind
}

type phase uint8

const (
	notStarted phase = iota
	awaitingCard
	awaitingRelease
	closed
)

type action uint8

const (
	authorizeCard action = iota + 1
	releaseReservation
)

type commandKey struct {
	payment paymentID
	action  action
}

type command struct {
	key           commandKey
	causedBy      messageID
	authorization authorizationID
	reservation   reservationID
}

type saga struct {
	phase         phase
	authorization authorizationID
	reservation   reservationID
}

// NewSaga は、確保済みの在庫と承認を待つカード試行を結び付ける。
func NewSaga(authorization authorizationID, reservation reservationID) saga {
	return saga{phase: awaitingCard, authorization: authorization, reservation: reservation}
}

func (s saga) decide(event fact) (saga, *command) {
	switch {
	case s.phase == notStarted && event.kind == checkoutStarted:
		next := NewSaga(event.authorization, event.reservation)
		return next, &command{
			key: commandKey{event.payment, authorizeCard}, causedBy: event.id,
			authorization: next.authorization,
		}
	case s.phase == awaitingCard && event.kind == cardDeclined && event.authorization == s.authorization:
		s.phase = awaitingRelease
		return s, &command{
			key: commandKey{event.payment, releaseReservation}, causedBy: event.id,
			reservation: s.reservation,
		}
	case s.phase == awaitingRelease && event.kind == reservationReleased && event.reservation == s.reservation:
		s.phase = closed
	}
	return s, nil
}
