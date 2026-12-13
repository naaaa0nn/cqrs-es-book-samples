// Package chapter04 は集約の書き込み境界と補償を示す。
package chapter04

import (
	"errors"
	"sync"
)

// DocumentID は集計の単位となる文書の識別子。公式の HelpfulId.documentId に対応する。
type DocumentID string

// UserID は評価を付ける利用者の識別子。公式の MarkAsHelpfulCommand.userId に対応する。
type UserID string

// HelpfulKey は一人分の評価を識別する複合キー。公式の HelpfulId に対応する。
type HelpfulKey struct {
	Document DocumentID
	User     UserID
}

var (
	ErrConflict        = errors.New("保存済みの版が変わった")
	ErrAlreadyUnmarked = errors.New("評価は付いていない")
)

// helpfulEvent は評価した事実と解除した事実を marked で区別する。公式の HelpfulMarkedEvent と HelpfulUnmarkedEvent に対応する。
type helpfulEvent struct {
	key    HelpfulKey
	marked bool
}

// Helpful は一人分の評価の有無を判断する集約。公式の Helpful と HelpfulAggregateAdapter の状態を一つに持つ。
type Helpful struct {
	key     HelpfulKey
	marked  bool
	version int
	pending []helpfulEvent
}

// LoadHelpful は一人分の評価を保存済みの事実から復元する。
// Axon が HelpfulAggregateAdapter.on に過去のイベントを順に渡す処理に対応する。
func (s *HelpfulStore) LoadHelpful(key HelpfulKey) *Helpful {
	s.mu.Lock()
	defer s.mu.Unlock()
	h := &Helpful{key: key}
	for _, event := range s.streams[key] {
		h.apply(event)
		h.version++
	}
	return h
}

// Toggle は現在の評価の有無から次の事実を決める。公式の Helpful.create と Helpful.toggleHelpful に対応する。
func (h *Helpful) Toggle() {
	h.raise(helpfulEvent{key: h.key, marked: !h.marked})
}

// Unmark は評価済みの場合に解除の事実を起こす。公式の Helpful.unmark に対応する。
func (h *Helpful) Unmark() error {
	if !h.marked {
		return ErrAlreadyUnmarked
	}
	h.raise(helpfulEvent{key: h.key})
	return nil
}

// raise は新しい事実を集約に反映して保存待ちに積む。HelpfulAggregateAdapter.handle が呼ぶ AggregateLifecycle.apply に対応する。
func (h *Helpful) raise(event helpfulEvent) {
	h.apply(event)
	h.pending = append(h.pending, event)
}

// apply は保存済みの事実からも同じ評価状態を作る。公式の HelpfulAggregateAdapter.on と Helpful.applyEvent に対応する。
func (h *Helpful) apply(event helpfulEvent) {
	h.marked = event.marked
}

// HelpfulStore は評価ごとの列と、投影用に横断して読める保存順の列を持つ。Axon が HelpfulAggregateAdapter に対して使うイベントストアの模型。
type HelpfulStore struct {
	mu      sync.Mutex
	streams map[HelpfulKey][]helpfulEvent
	log     []helpfulEvent
}

// NewHelpfulStore は公式の HelpfulId に対応する複合キーで列を分けるための、空のイベントストアを作る。
func NewHelpfulStore() *HelpfulStore {
	return &HelpfulStore{streams: make(map[HelpfulKey][]helpfulEvent)}
}

// Save は読み込み時の版が最新のときだけ評価の事実を追記する。
// HelpfulAggregateAdapter.handle で発生したイベントの、Axon による確定時の保存に対応する。
func (s *HelpfulStore) Save(h *Helpful) error {
	s.mu.Lock()
	defer s.mu.Unlock()
	if len(s.streams[h.key]) != h.version {
		return ErrConflict
	}
	s.streams[h.key] = append(s.streams[h.key], h.pending...)
	s.log = append(s.log, h.pending...)
	h.version += len(h.pending)
	h.pending = nil
	return nil
}

// HelpfulProjection は文書ごとの評価件数を持つ照会モデル。公式の DocumentViewProjection に対応する。
type HelpfulProjection struct {
	counts map[DocumentID]int
	cursor int
}

// NewHelpfulProjection は DocumentViewProjection に対応する空の投影を作り、ログの先頭から読めるようにする。
func NewHelpfulProjection() *HelpfulProjection {
	return &HelpfulProjection{counts: make(map[DocumentID]int)}
}

// CatchUp は確定済みの事実を投影の続きから読む。投影は一人の処理担当が更新する。
// 公式の DocumentViewProjection.on へのイベント配送と件数更新に対応する。
func (p *HelpfulProjection) CatchUp(s *HelpfulStore) {
	s.mu.Lock()
	defer s.mu.Unlock()
	for _, event := range s.log[p.cursor:] {
		if event.marked {
			p.counts[event.key.Document]++
		} else {
			p.counts[event.key.Document]--
		}
		p.cursor++
	}
}

// Count は投影が処理済みの範囲で評価の件数を返す。公式の DocumentQueryHandler.handle が返す照会値の一部に対応する。
func (p *HelpfulProjection) Count(id DocumentID) int {
	return p.counts[id]
}

// DocumentWithHelpful は文書と全員の評価に一つの保存版を持つ独自の比較例。公式の DocumentAggregateAdapter と HelpfulAggregateAdapter を分ける設計と比べられる。
type DocumentWithHelpful struct {
	version int
	votes   map[UserID]bool
}

// NewDocumentWithHelpful は公式の DocumentAggregateAdapter と HelpfulAggregateAdapter を分ける設計との比較用に、評価を一つの版に収める文書を作る。
func NewDocumentWithHelpful() *DocumentWithHelpful {
	return &DocumentWithHelpful{votes: make(map[UserID]bool)}
}

// SaveToggle は読み込み時の版を照合し、その文書の現在状態を更新する。
// 公式の Helpful.toggleHelpful 相当の判断を、比較のために文書単位の保存境界に置く。
func (d *DocumentWithHelpful) SaveToggle(expectedVersion int, user UserID) error {
	if expectedVersion != d.version {
		return ErrConflict
	}
	d.votes[user] = !d.votes[user]
	d.version++
	return nil
}

// Version は比較用の文書全体の現在版を返す。公式の HelpfulAggregateAdapter では Axon が一人分の列ごとに版を管理する。
func (d *DocumentWithHelpful) Version() int { return d.version }
