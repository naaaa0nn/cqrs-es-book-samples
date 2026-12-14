package projection

import (
	"errors"
	"fmt"
	"hash/fnv"
	"maps"
	"slices"
	"sync"

	scaling "github.com/naaaa0nn/cqrs-es-book-samples/10/go"
)

type event struct {
	document string
	sequence int
	delta    int // 連番 0 の作成は 0、以後は追加の +1 または取消の -1。
}

type view struct {
	count   int
	version int
}

type lease struct {
	segment scaling.Segment
	epoch   uint64
}

type checkpoint struct {
	epoch    uint64
	position int
}

type batch struct {
	lease    lease
	position int
	events   []event
}

// Processor は文書の投影行、担当範囲、範囲ごとの処理位置をメモリ上で確定する模型。
type Processor struct {
	mu          sync.Mutex
	journal     []event
	rows        map[string]view
	checkpoints map[scaling.Segment]checkpoint
	epoch       uint64
}

// NewProcessor は確定順に並んだ文書の履歴と、全件を担当する最初の処理権を用意する。
func NewProcessor(journal []event) (*Processor, lease) {
	p := &Processor{
		journal:     slices.Clone(journal),
		rows:        make(map[string]view),
		checkpoints: make(map[scaling.Segment]checkpoint),
	}
	return p, p.assign(scaling.RootSegment(), 0)
}

var (
	errLease    = errors.New("その処理権は失効した")
	errPosition = errors.New("処理位置が先に更新された")
	errSequence = errors.New("文書の履歴を適用できない")
)

func (p *Processor) assign(segment scaling.Segment, position int) lease {
	p.epoch++
	p.checkpoints[segment] = checkpoint{p.epoch, position}
	return lease{segment, p.epoch}
}

func (p *Processor) position(owner lease) (int, error) {
	current, exists := p.checkpoints[owner.segment]
	if !exists || owner.epoch != current.epoch {
		return 0, errLease
	}
	return current.position, nil
}

func (p *Processor) handoff(old lease) (lease, error) {
	p.mu.Lock()
	defer p.mu.Unlock()
	position, err := p.position(old)
	if err != nil {
		return lease{}, err
	}
	return p.assign(old.segment, position), nil
}

func (p *Processor) split(parent lease) (lease, lease, error) {
	p.mu.Lock()
	defer p.mu.Unlock()
	position, err := p.position(parent)
	if err != nil {
		return lease{}, lease{}, err
	}
	left, right, err := parent.segment.Split()
	if err != nil {
		return lease{}, lease{}, err
	}
	delete(p.checkpoints, parent.segment)
	return p.assign(left, position), p.assign(right, position), nil
}

func (p *Processor) merge(left, right lease) (lease, error) {
	p.mu.Lock()
	defer p.mu.Unlock()
	leftPosition, err := p.position(left)
	if err != nil {
		return lease{}, err
	}
	rightPosition, err := p.position(right)
	if err != nil {
		return lease{}, err
	}
	parent, err := left.segment.Merge(right.segment)
	if err != nil {
		return lease{}, err
	}
	delete(p.checkpoints, left.segment)
	delete(p.checkpoints, right.segment)
	return p.assign(parent, min(leftPosition, rightPosition)), nil
}

// read は担当に関係なく、指定した全体位置までの確定済み入力を取る。
func (p *Processor) read(owner lease, through int) (batch, error) {
	p.mu.Lock()
	defer p.mu.Unlock()
	position, err := p.position(owner)
	if err != nil {
		return batch{}, err
	}
	if through < position || through > len(p.journal) {
		return batch{}, errPosition
	}
	return batch{owner, position, p.journal[position:through]}, nil
}

// commit は処理権と開始位置を照合し、投影行と処理位置を同時に進める。
func (p *Processor) commit(input batch) error {
	p.mu.Lock()
	defer p.mu.Unlock()
	position, err := p.position(input.lease)
	if err != nil {
		return err
	}
	if input.position != position {
		return errPosition
	}
	changed := make(map[string]view)
	for _, fact := range input.events {
		if !input.lease.segment.Matches(documentHash(fact.document)) {
			continue
		}
		row, pending := changed[fact.document]
		if !pending {
			row = p.rows[fact.document]
		}
		if fact.sequence < row.version {
			continue // 統合で処理位置を戻しても、反映済みの行は増減しない。
		}
		next, err := apply(row, fact)
		if err != nil {
			return err
		}
		changed[fact.document] = next
	}
	maps.Copy(p.rows, changed)
	p.checkpoints[input.lease.segment] = checkpoint{input.lease.epoch, position + len(input.events)}
	return nil
}

func apply(row view, fact event) (view, error) {
	if fact.sequence != row.version ||
		(row.version == 0 && fact.delta != 0) ||
		(row.version > 0 && fact.delta != 1 && fact.delta != -1) ||
		row.count+fact.delta < 0 {
		return view{}, fmt.Errorf("%w: %s の連番 %d", errSequence, fact.document, fact.sequence)
	}
	return view{count: row.count + fact.delta, version: row.version + 1}, nil
}

func documentHash(id string) uint32 {
	hash := fnv.New32a()
	_, _ = hash.Write([]byte(id))
	return hash.Sum32()
}
