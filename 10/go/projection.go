package scaling

import (
	"errors"
	"fmt"
	"maps"
)

// EventKind は公式の文書作成・評価追加・評価取消の三つのイベント型を模型で識別する。
type EventKind struct{ name string }

var (
	documentCreated = EventKind{"文書作成"}
	helpfulMarked   = EventKind{"参考になった"}
	helpfulUnmarked = EventKind{"参考になったを取り消した"}
)

// Sequence は一つの文書で作成から更新への順序を確かめる連番。公式 OrderEventOrderingTest の検査に対応する。
type Sequence int

// Position は入力全体のどこまで読んだかを表す。公式のプロセッサが保存するトークンに当たる。
type Position int

// Count は公式 DocumentView の helpfulCount に当たる照会用の合計。
type Count int

// Event は公式 BatchingDocumentViewProjection.on が受ける文書の事実を、順序検査用の連番とともに運ぶ。
type Event struct {
	Document DocumentID
	Sequence Sequence
	Kind     EventKind
}

// DocumentView は公式 DocumentView に当たり、評価の合計と反映した文書内連番を持つ。
type DocumentView struct {
	Helpful      Count
	LastSequence Sequence
}

// Projection は公式 BatchingDocumentViewProjection の行とプロセッサの再開位置を、担当ごとに持つ模型。
type Projection struct {
	segment  Segment
	position Position
	rows     map[DocumentID]DocumentView
}

// NewProjection は公式のプロセッサの担当に対応する、空の照会行と再開位置を用意する。
func NewProjection(segment Segment) *Projection {
	return &Projection{segment: segment, rows: make(map[DocumentID]DocumentView)}
}

var (
	ErrSequence      = errors.New("文書のイベント順序が不正です")
	ErrPosition      = errors.New("バッチの開始位置が現在の位置と一致しません")
	ErrEvent         = errors.New("未知のイベントです")
	ErrNegativeCount = errors.New("参考になった数が負になりました")
)

// ApplyBatch は公式 BatchingDocumentViewProjection.addPending と flush に対応し、担当の行と再開位置を一緒に確定する。
func (p *Projection) ApplyBatch(from Position, events []Event) (int, error) {
	if from != p.position {
		return 0, ErrPosition
	}
	changed := make(map[DocumentID]DocumentView)
	for _, event := range events {
		if !belongsTo(p.segment, event) {
			continue
		}
		row, pending := changed[event.Document]
		if !pending {
			row = p.rows[event.Document]
		}
		if event.Sequence != row.LastSequence+1 {
			return 0, fmt.Errorf("%w: %s の連番 %d", ErrSequence, event.Document.value, event.Sequence)
		}
		switch event.Kind {
		case documentCreated:
			if row.LastSequence != 0 {
				return 0, ErrSequence
			}
		case helpfulMarked:
			if row.LastSequence == 0 {
				return 0, ErrSequence
			}
			row.Helpful++
		case helpfulUnmarked:
			if row.LastSequence == 0 {
				return 0, ErrSequence
			}
			row.Helpful--
			if row.Helpful < 0 {
				return 0, ErrNegativeCount
			}
		default:
			return 0, ErrEvent
		}
		row.LastSequence = event.Sequence
		changed[event.Document] = row
	}
	maps.Copy(p.rows, changed)
	p.position += Position(len(events))
	return len(changed), nil
}
