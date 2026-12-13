package scaling

import (
	"errors"
	"hash/fnv"
)

type TenantID struct{ value string }
type DocumentID struct{ value string }

type CommandTarget struct {
	Tenant   TenantID
	Document DocumentID
}

type RoutingKey struct {
	scope string
	value string
}

var ErrMissingTarget = errors.New("対象の文書IDが必要です")

func (c CommandTarget) RoutingKey() (RoutingKey, error) {
	if c.Document.value == "" {
		return RoutingKey{}, ErrMissingTarget
	}
	if c.Tenant.value != "" {
		return RoutingKey{"tenant", c.Tenant.value}, nil
	}
	return RoutingKey{"document", c.Document.value}, nil
}

type Segment struct{ ID, Mask uint32 }

func RootSegment() Segment { return Segment{} }

func (s Segment) Matches(hash uint32) bool { return hash&s.Mask == s.ID }

var ErrSegmentDepth = errors.New("これ以上セグメントを分割できません")

func (s Segment) Split() (Segment, Segment, error) {
	if s.Mask == ^uint32(0) {
		return Segment{}, Segment{}, ErrSegmentDepth
	}
	bit := s.Mask + 1
	return Segment{s.ID, s.Mask | bit}, Segment{s.ID | bit, s.Mask | bit}, nil
}

var ErrNotSiblings = errors.New("同じ親のセグメントが必要です")

func (s Segment) Merge(other Segment) (Segment, error) {
	if s.Mask == 0 || s.Mask != other.Mask {
		return Segment{}, ErrNotSiblings
	}
	bit := (s.Mask >> 1) + 1
	if s.ID^other.ID != bit {
		return Segment{}, ErrNotSiblings
	}
	return Segment{s.ID &^ bit, s.Mask >> 1}, nil
}

func (id DocumentID) hash() uint32 {
	hash := fnv.New32a()
	_, _ = hash.Write([]byte(id.value))
	return hash.Sum32()
}

func belongsTo(segment Segment, event Event) bool {
	return segment.Matches(event.Document.hash())
}
