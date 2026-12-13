package chapter06

type Status struct{ name string }

var (
	Pending      = Status{"pending"}
	AwaitingBank = Status{"awaiting_bank"}
	Completed    = Status{"completed"}
	Rejected     = Status{"rejected"}
	Uncertain    = Status{"uncertain"}
)

type StatusProjection struct {
	cursor   int
	statuses map[ProcessID]Status
}

func NewStatusProjection() *StatusProjection {
	return &StatusProjection{statuses: make(map[ProcessID]Status)}
}

// CatchUp は保存済みの事実から読み取り用の状態だけを更新する。
func (p *StatusProjection) CatchUp(w *Workflow) {
	for _, event := range w.log[p.cursor:] {
		switch event.Kind {
		case PaymentAccepted:
			p.statuses[event.ID] = Pending
		case BankTransferAsked:
			p.statuses[event.ID] = AwaitingBank
		case CreditRejected:
			p.statuses[event.ID] = Rejected
		case CreditCallFailed, BankTransferFailed:
			p.statuses[event.ID] = Uncertain
		case PaymentCompleted:
			p.statuses[event.ID] = Completed
		}
		p.cursor++
	}
}

// Poll は現在投影済みの値を返す。false はその ID がまだ見えていないことを表す。
func (p *StatusProjection) Poll(id ProcessID) (Status, bool) {
	status, ok := p.statuses[id]
	return status, ok
}
