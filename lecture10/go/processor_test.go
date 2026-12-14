package projection

import (
	"errors"
	"testing"
)

func TestSplitHandoffAndMergeDoNotLoseOrDoubleCountEvents(t *testing.T) {
	p, root := NewProcessor([]event{
		{"doc-a", 0, 0}, {"doc-b", 0, 0}, {"doc-a", 1, 1},
		{"doc-b", 1, 1}, {"doc-a", 2, -1}, {"doc-b", 2, 1},
	})
	advance(t, p, root, 2)
	oldParentBatch := read(t, p, root, 6)
	b, a, err := p.split(root)
	if err != nil {
		t.Fatal(err)
	}
	if a.segment.ID != 1 || !a.segment.Matches(documentHash("doc-a")) ||
		!b.segment.Matches(documentHash("doc-b")) {
		t.Fatal("文書が想定のセグメントに割り当てられなかった")
	}
	if err := p.commit(oldParentBatch); !errors.Is(err, errLease) {
		t.Fatalf("分割前の処理権 = %v", err)
	}

	ready := []batch{read(t, p, a, 3), read(t, p, b, 6)}
	results := make(chan error, len(ready))
	for _, input := range ready {
		go func() { results <- p.commit(input) }()
	}
	for range ready {
		if err := <-results; err != nil {
			t.Fatal(err)
		}
	}
	oldBatch := read(t, p, a, 5)
	newA, err := p.handoff(a)
	if err != nil {
		t.Fatal(err)
	}
	nextBatch := read(t, p, newA, 5)
	if nextBatch.position != 3 {
		t.Fatalf("引き継いだ位置 = %d", nextBatch.position)
	}
	if err := p.commit(oldBatch); !errors.Is(err, errLease) {
		t.Fatalf("引き継ぎ前の処理権 = %v", err)
	}
	if err := p.commit(nextBatch); err != nil {
		t.Fatal(err)
	}
	oldChildBatch := read(t, p, newA, 6)

	merged, err := p.merge(b, newA)
	if err != nil {
		t.Fatal(err)
	}
	if merged.segment != root.segment {
		t.Fatalf("統合後のセグメント = %v、分割前 = %v", merged.segment, root.segment)
	}
	if err := p.commit(oldParentBatch); !errors.Is(err, errLease) {
		t.Fatalf("統合で親のセグメントが復活した後の旧処理権 = %v", err)
	}
	if err := p.commit(oldChildBatch); !errors.Is(err, errLease) {
		t.Fatalf("統合前の処理権 = %v", err)
	}
	replay := read(t, p, merged, 6)
	if replay.position != 5 {
		t.Fatalf("統合した位置 = %d", replay.position)
	}
	if err := p.commit(replay); err != nil {
		t.Fatal(err)
	}
	if p.rows["doc-a"] != (view{0, 3}) || p.rows["doc-b"] != (view{2, 3}) {
		t.Fatalf("復旧後の投影 = %v", p.rows)
	}
	if err := p.commit(replay); !errors.Is(err, errPosition) {
		t.Fatalf("確定したバッチの再試行 = %v", err)
	}
}

func TestOutOfOrderDeltaDoesNotAdvanceCheckpoint(t *testing.T) {
	p, root := NewProcessor([]event{
		{"doc-a", 0, 0}, {"doc-a", 1, 1}, {"doc-a", 3, -1}, {"doc-a", 2, 1},
	})
	advance(t, p, root, 1)
	if err := p.commit(read(t, p, root, 4)); !errors.Is(err, errSequence) {
		t.Fatalf("順序逆転 = %v", err)
	}
	if p.rows["doc-a"] != (view{0, 1}) || read(t, p, root, 4).position != 1 {
		t.Fatalf("失敗したバッチが確定した: %v", p.rows)
	}
}

func read(t *testing.T, p *Processor, owner lease, through int) batch {
	t.Helper()
	result, err := p.read(owner, through)
	if err != nil {
		t.Fatal(err)
	}
	return result
}

func advance(t *testing.T, p *Processor, owner lease, through int) {
	t.Helper()
	if err := p.commit(read(t, p, owner, through)); err != nil {
		t.Fatal(err)
	}
}
