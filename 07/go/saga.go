package chapter07

// CommandKind はサーガが次に依頼する操作を区別する。公式の ExecuteCreditPaymentCommand や CompletePaymentProcessCommand などに対応する。
type CommandKind struct{ name string }

var (
	ExecuteCreditPayment = CommandKind{"ExecuteCreditPayment"}
	RequestBankTransfer  = CommandKind{"RequestBankTransfer"}
	CompletePayment      = CommandKind{"CompletePayment"}
	NotifyCompletion     = CommandKind{"NotifyCompletion"}
	CancelPayment        = CommandKind{"CancelPayment"}
)

// Command は次の依頼を支払い ID と追跡用の相関 ID に結び付ける。公式の PaymentProcessSaga.on が送る各コマンドの模型。
type Command struct {
	Payment     ProcessID
	Correlation ProcessID
	Kind        CommandKind
}

// Saga は稼働時の事実を受け、次に依頼するコマンドを決める。公式の PaymentProcessSaga に対応する。
type Saga struct {
	progress map[ProcessID]progress
}

// progress は支払いごとの進行を覚え、次の操作が可能かを判断する。公式の PaymentProcessSaga に対し、教材では手段と直近の段階も明示的に持つ。
type progress struct {
	method Method
	stage  EventKind
}

// NewSaga は公式の PaymentProcessSaga を支払い ID ごとに開始できる空の進行状態を作る。
func NewSaga() *Saga {
	return &Saga{progress: make(map[ProcessID]progress)}
}

// Active は次の事実を待っている支払いかを返す。公式の PaymentProcessSaga が SagaLifecycle.end を呼んだ後に対応する進行は終了済みと扱う。
func (s *Saga) Active(id ProcessID) bool {
	p, exists := s.progress[id]
	return exists && p.stage != CreditRejected && p.stage != Notified
}

// On はペイロードの支払い ID で進行を取り出し、相関情報を後続コマンドへ渡す。
// 公式の PaymentProcessSaga.on が持つイベントからコマンドへの規則に対応する。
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
