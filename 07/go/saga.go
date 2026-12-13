package chapter07

type CommandKind struct{ name string }

var (
	ExecuteCreditPayment = CommandKind{"ExecuteCreditPayment"}
	RequestBankTransfer  = CommandKind{"RequestBankTransfer"}
	CompletePayment      = CommandKind{"CompletePayment"}
	NotifyCompletion     = CommandKind{"NotifyCompletion"}
	CancelPayment        = CommandKind{"CancelPayment"}
)

type Command struct {
	Payment     ProcessID
	Correlation ProcessID
	Kind        CommandKind
}

// Saga は稼働時に事実を受け、次に依頼するコマンドを決める。
type Saga struct {
	progress map[ProcessID]progress
}

type progress struct {
	method Method
	stage  EventKind
}

func NewSaga() *Saga {
	return &Saga{progress: make(map[ProcessID]progress)}
}

func (s *Saga) Active(id ProcessID) bool {
	p, exists := s.progress[id]
	return exists && p.stage != CreditRejected && p.stage != Notified
}

// On はペイロードの支払い ID で進行を取り出し、相関情報を後続コマンドへ渡す。
func (s *Saga) On(event Message) (Command, bool) {
	if event.Payment == "" {
		return Command{}, false
	}
	p, exists := s.progress[event.Payment]
	command := Command{Payment: event.Payment, Correlation: event.Correlation}
	switch {
	case event.Kind == Accepted && !exists:
		switch event.Method {
		case Credit:
			command.Kind = ExecuteCreditPayment
		case Bank:
			command.Kind = RequestBankTransfer
		default:
			return Command{}, false
		}
		p.method = event.Method
	case event.Kind == CreditAccepted && p.stage == Accepted && p.method == Credit:
		command.Kind = CompletePayment
	case event.Kind == Completed && p.stage == CreditAccepted:
		command.Kind = NotifyCompletion
	case event.Kind == CreditRejected && p.stage == Accepted && p.method == Credit:
		command.Kind = CancelPayment
	case event.Kind == Notified && p.stage == Completed:
		// 終了した支払いも覚え、受付の再配信で再開するのを防ぐ。
	default:
		return Command{}, false
	}
	p.stage = event.Kind
	s.progress[event.Payment] = p
	if event.Kind == Notified {
		return Command{}, false
	}
	return command, true
}
