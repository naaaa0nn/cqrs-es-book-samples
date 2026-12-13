// Package chapter04 は集約の書き込み境界と補償を示す。
package chapter04

import (
	"errors"
	"sync"
)

type DocumentID string
type UserID string

type HelpfulKey struct {
	Document DocumentID
	User     UserID
}

var (
	ErrConflict        = errors.New("保存済みの版が変わった")
	ErrAlreadyUnmarked = errors.New("評価は付いていない")
)

type helpfulEvent struct {
	key    HelpfulKey
	marked bool
}

type Helpful struct {
	key     HelpfulKey
	marked  bool
	version int
	pending []helpfulEvent
}

// LoadHelpful は一人分の評価を、保存済みの事実から復元する。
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

func (h *Helpful) Toggle() {
	h.raise(helpfulEvent{key: h.key, marked: !h.marked})
}

func (h *Helpful) Unmark() error {
	if !h.marked {
		return ErrAlreadyUnmarked
	}
	h.raise(helpfulEvent{key: h.key})
	return nil
}

func (h *Helpful) raise(event helpfulEvent) {
	h.apply(event)
	h.pending = append(h.pending, event)
}

func (h *Helpful) apply(event helpfulEvent) {
	h.marked = event.marked
}

type HelpfulStore struct {
	mu      sync.Mutex
	streams map[HelpfulKey][]helpfulEvent
	log     []helpfulEvent
}

func NewHelpfulStore() *HelpfulStore {
	return &HelpfulStore{streams: make(map[HelpfulKey][]helpfulEvent)}
}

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

type HelpfulProjection struct {
	counts map[DocumentID]int
	cursor int
}

func NewHelpfulProjection() *HelpfulProjection {
	return &HelpfulProjection{counts: make(map[DocumentID]int)}
}

// CatchUp は確定済みの事実を投影の続きから読む。投影は一人の処理担当が更新する。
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

func (p *HelpfulProjection) Count(id DocumentID) int {
	return p.counts[id]
}

// DocumentWithHelpful は文書と全員の評価に一つの保存版を持つ比較用の状態保存モデル。
type DocumentWithHelpful struct {
	version int
	votes   map[UserID]bool
}

func NewDocumentWithHelpful() *DocumentWithHelpful {
	return &DocumentWithHelpful{votes: make(map[UserID]bool)}
}

// SaveToggle は読み込み時の版を照合し、その文書の現在状態を更新する。
func (d *DocumentWithHelpful) SaveToggle(expectedVersion int, user UserID) error {
	if expectedVersion != d.version {
		return ErrConflict
	}
	d.votes[user] = !d.votes[user]
	d.version++
	return nil
}

func (d *DocumentWithHelpful) Version() int { return d.version }
