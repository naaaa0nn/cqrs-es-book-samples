package scaling

import (
	"errors"
	"fmt"
	"maps"
)

type EventKind struct{ name string }

var (
	documentCreated = EventKind{"文書作成"}
	helpfulMarked   = EventKind{"参考になった"}
	helpfulUnmarked = EventKind{"参考になったを取り消した"}
)

type Sequence int
type Position int
type Count int

type Event struct {
	Document DocumentID
	Sequence Sequence
	Kind     EventKind
}

type DocumentView struct {
	Helpful      Count
	LastSequence Sequence
}

type Projection struct {
	segment  Segment
	position Position
	rows     map[DocumentID]DocumentView
}

func NewProjection(segment Segment) *Projection {
	return &Projection{segment: segment, rows: make(map[DocumentID]DocumentView)}
}

var (
	ErrSequence      = errors.New("文書のイベント順序が不正です")
	ErrPosition      = errors.New("バッチの開始位置が現在の位置と一致しません")
	ErrEvent         = errors.New("未知のイベントです")
	ErrNegativeCount = errors.New("参考になった数が負になりました")
)

// ApplyBatch は全入力位置を進め、担当セグメントの行更新をまとめて確定する。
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
