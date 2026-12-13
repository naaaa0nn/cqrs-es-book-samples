package chapter06

// Status は利用者が照会する支払いの状態。公式の _24 の PaymentStatus に対応し、独自例では着金待ちと成否不明を区別する。
type Status struct{ name string }

var (
	Pending      = Status{"pending"}
	AwaitingBank = Status{"awaiting_bank"}
	Completed    = Status{"completed"}
	Rejected     = Status{"rejected"}
	Uncertain    = Status{"uncertain"}
)

// StatusProjection は集約と外部サービスの事実から支払い ID ごとの照会値を作る。公式の PaymentStatusProjection に対応する。
type StatusProjection struct {
	cursor   int
	statuses map[ProcessID]Status
}

// NewStatusProjection は公式の PaymentStatusProjection に対応する空の照会モデルを作る。受付が投影されるまでは値を持たない。
func NewStatusProjection() *StatusProjection {
	return &StatusProjection{statuses: make(map[ProcessID]Status)}
}

// CatchUp は保存済みの事実から読み取り用の状態だけを更新する。公式の PaymentStatusProjection.on に対応する。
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
// 公式の PaymentStatusProjection.handle に対応する。
func (p *StatusProjection) Poll(id ProcessID) (Status, bool) {
	status, ok := p.statuses[id]
	return status, ok
}
