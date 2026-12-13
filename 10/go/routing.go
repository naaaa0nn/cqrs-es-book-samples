package scaling

import (
	"errors"
	"hash/fnv"
)

// TenantID は公式 HasTenantId.getTenantId に当たり、コマンドの配送先を選ぶキーになる。
type TenantID struct{ value string }

// DocumentID は公式の文書イベントの documentId に当たり、投影行と順序制御単位を識別する。
type DocumentID struct{ value string }

// CommandTarget は公式 TenantAwareRoutingStrategy が受けるコマンドの配送情報に当たる。
type CommandTarget struct {
	Tenant   TenantID
	Document DocumentID
}

// RoutingKey は公式 RoutingStrategy の出力に当たり、配送する単位とその値を表す。
type RoutingKey struct {
	scope string
	value string
}

// ErrMissingTarget は教材のコマンドに対象文書がないことを示す。
var ErrMissingTarget = errors.New("対象の文書IDが必要です")

// RoutingKey は公式 TenantAwareRoutingStrategy.getRoutingKey に当たり、テナント付きならテナント、その他は文書で配送する。
func (c CommandTarget) RoutingKey() (RoutingKey, error) {
	if c.Document.value == "" {
		return RoutingKey{}, ErrMissingTarget
	}
	if c.Tenant.value != "" {
		return RoutingKey{"tenant", c.Tenant.value}, nil
	}
	return RoutingKey{"document", c.Document.value}, nil
}

// Segment は公式の Segment に当たり、順序制御キーを担当する範囲をIDとマスクで持つ。
type Segment struct{ ID, Mask uint32 }

// RootSegment は公式の初期セグメント数1に対応し、全順序制御キーを一つで担当する。
func RootSegment() Segment { return Segment{} }

// Matches は公式 Segment.matches に当たり、ハッシュのマスク対象ビットで担当を判定する。
func (s Segment) Matches(hash uint32) bool { return hash&s.Mask == s.ID }

// ErrSegmentDepth は模型のマスクに分割用のビットが残っていないことを示す。
var ErrSegmentDepth = errors.New("これ以上セグメントを分割できません")

// Split は公式 ProcessorSegmentController.splitSegment の模型で、担当範囲を二つに分ける。
func (s Segment) Split() (Segment, Segment, error) {
	if s.Mask == ^uint32(0) {
		return Segment{}, Segment{}, ErrSegmentDepth
	}
	bit := s.Mask + 1
	return Segment{s.ID, s.Mask | bit}, Segment{s.ID | bit, s.Mask | bit}, nil
}

// ErrNotSiblings は統合するセグメントが同じ分割で生まれた組ではないことを示す。
var ErrNotSiblings = errors.New("同じ親のセグメントが必要です")

// Merge は公式 ProcessorSegmentController.mergeSegment の模型で、兄弟の担当範囲を元に戻す。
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

// hash は公式 SegmentMaskFormulaTest の String.hashCode に当たる計算を Go の FNV-1a で行う。
func (id DocumentID) hash() uint32 {
	hash := fnv.New32a()
	_, _ = hash.Write([]byte(id.value))
	return hash.Sum32()
}

// belongsTo は公式 SegmentMaskFormulaTest の割当と同様に、文書IDで担当を判定する。
func belongsTo(segment Segment, event Event) bool {
	return segment.Matches(event.Document.hash())
}
