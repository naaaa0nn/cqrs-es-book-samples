package operations

import "errors"

type StockAdded struct {
	ProductID uint
	Quantity  int
}

var (
	ErrSegment  = errors.New("存在しないセグメントです")
	ErrQuantity = errors.New("この投影は正の入荷数だけを受け付けます")
)

// Processor は単一実行者向けの模型。トークンは次に読む配列位置を表す。
type Processor struct {
	log        []StockAdded
	next       []int
	quantities map[uint]int
}

func NewProcessor() *Processor {
	return &Processor{next: []int{0}, quantities: make(map[uint]int)}
}

func (p *Processor) Append(event StockAdded) {
	p.log = append(p.log, event)
}

func (p *Processor) Quantity(id uint) int {
	return p.quantities[id]
}

func (p *Processor) Positions() []int {
	return append([]int(nil), p.next...)
}

// Split は処理を止めて全セグメントを倍にする。子は親の位置を引き継ぐ。
func (p *Processor) Split() {
	p.next = append(p.next, p.next...)
}

// Reset は全セグメントを先頭に戻し、投影を作り直せるようにする。
func (p *Processor) Reset() {
	clear(p.next)
	clear(p.quantities)
}

// Step は1件だけ読む。別セグメントの行なら処理せず位置を進める。
// 自分の行を処理する場合、失敗しうる確認を終えてから投影と位置を更新する。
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
