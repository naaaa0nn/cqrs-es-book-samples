package operations

import "errors"

// StockAdded は投影に渡す入荷の事実。公式 _63 の UserProjection.on が受け取る事実を入荷数量に置き換えた例。
type StockAdded struct {
	ProductID uint
	Quantity  int
}

var (
	// ErrSegment は指定の担当範囲がないことを示す。公式 _45 の SegmentManagementController が管理するセグメントに対応する。
	ErrSegment = errors.New("存在しないセグメントです")
	// ErrQuantity は担当イベントの処理失敗を再現する。公式 _68 の TokenAdvanceOnSuccessTest が扱う失敗に対応する。
	ErrQuantity = errors.New("この投影は正の入荷数だけを受け付けます")
)

// Processor はセグメント別の処理位置を持つ単一実行者の模型。公式 _41 の StreamingEventProcessor に対応する。
type Processor struct {
	log        []StockAdded
	next       []int
	quantities map[uint]int
}

// NewProcessor は1セグメントと空の投影で開始する。公式 _63 の TokenAndReadModelUpdateTest の初期セグメント設定に対応する。
func NewProcessor() *Processor {
	return &Processor{next: []int{0}, quantities: make(map[uint]int)}
}

// Append は事実を処理待ちの履歴に加える。公式 _68 の TokenAdvanceOnSuccessTest のイベント発行に当たる。
func (p *Processor) Append(event StockAdded) {
	p.log = append(p.log, event)
}

// Quantity は投影済みの数量を返す。公式 _63 の TokenAndReadModelUpdateTest が参照する読み取り行に対応する。
func (p *Processor) Quantity(id uint) int {
	return p.quantities[id]
}

// Positions はセグメント別に次に読む位置を返す。公式 _63 の TokenAndReadModelUpdateTest が調べる処理状況に対応する。
func (p *Processor) Positions() []int {
	return append([]int(nil), p.next...)
}

// Split は全セグメントを倍にする。子は親の位置を引き継ぐ。公式 _45 の SegmentManagementController.splitSegment の操作を模す。
func (p *Processor) Split() {
	p.next = append(p.next, p.next...)
}

// Reset は全セグメントを先頭に戻して投影を空にする。公式 _41 の ProjectionAdminController.resetProcessorToPosition の再生操作を模す。
func (p *Processor) Reset() {
	clear(p.next)
	clear(p.quantities)
}

// Step は次の1件を読み、担当分なら投影を更新する。公式 _63 の UserProjection.on とトークン更新の役割をここで担う。
// 担当外なら読み飛ばし、担当分なら成功時に位置を進める。失敗時に止まる挙動は公式 _68 に対応する。
func (p *Processor) Step(segment int) (bool, error) {
	if segment < 0 || segment >= len(p.next) {
		return false, ErrSegment
	}
	index := p.next[segment]
	if index == len(p.log) {
		return false, nil
	}
	event := p.log[index]
	if event.ProductID&uint(len(p.next)-1) == uint(segment) {
		if event.Quantity <= 0 {
			return false, ErrQuantity
		}
		p.quantities[event.ProductID] += event.Quantity
	}
	p.next[segment]++
	return true, nil
}
