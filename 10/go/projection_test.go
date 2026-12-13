package scaling

import (
	"errors"
	"testing"
)

// TestTenantRoutingAndAggregateSegmentationAreIndependent は同じテナントのコマンドが同じ配送キーになり、別の文書の投影を並列処理できることを確かめる。
func TestTenantRoutingAndAggregateSegmentationAreIndependent(t *testing.T) {
	a, b := DocumentID{"doc-a"}, DocumentID{"doc-b"}
	tenant := TenantID{"tenant-1"}
	keyA, err := (CommandTarget{tenant, a}).RoutingKey()
	if err != nil {
		t.Fatal(err)
	}
	keyB, err := (CommandTarget{tenant, b}).RoutingKey()
	if err != nil || keyA != keyB || keyA != (RoutingKey{"tenant", "tenant-1"}) {
		t.Fatalf("テナントのキー = %v, %v, %v", keyA, keyB, err)
	}
	key, err := (CommandTarget{Document: a}).RoutingKey()
	if err != nil || key != (RoutingKey{"document", "doc-a"}) {
		t.Fatalf("ドキュメントのキー = %v, %v", key, err)
	}

	left, right, err := RootSegment().Split()
	if err != nil {
		t.Fatal(err)
	}
	events := []Event{{a, 1, documentCreated}, {b, 1, documentCreated}, {a, 2, helpfulMarked}}
	merged, err := left.Merge(right)
	if err != nil || merged != RootSegment() {
		t.Fatalf("統合 = %v, %v", merged, err)
	}
	type result struct {
		projection *Projection
		writes     int
		err        error
	}
	results := make(chan result, 2)
	for _, segment := range []Segment{left, right} {
		go func() {
			projection := NewProjection(segment)
			writes, err := projection.ApplyBatch(0, events)
			results <- result{projection, writes, err}
		}()
	}
	for range 2 {
		outcome := <-results
		if outcome.err != nil || outcome.writes != 1 || outcome.projection.position != 3 {
			t.Fatalf("セグメントの投影 = %+v", outcome)
		}
		if belongsTo(outcome.projection.segment, events[0]) {
			if row := outcome.projection.rows[a]; row != (DocumentView{1, 2}) {
				t.Fatalf("doc-a = %+v", row)
			}
		} else if row := outcome.projection.rows[b]; row != (DocumentView{0, 1}) {
			t.Fatalf("doc-b = %+v", row)
		}
	}
}

// TestBatchCoalescesWritesAndRetriesFromSamePosition は文書ごとの更新集約と、連番が欠けた場合に行と位置が進まないことを確かめる。
func TestBatchCoalescesWritesAndRetriesFromSamePosition(t *testing.T) {
	doc := DocumentID{"doc-a"}
	projection := NewProjection(RootSegment())
	writes, err := projection.ApplyBatch(0, []Event{{doc, 1, documentCreated}})
	if err != nil || writes != 1 {
		t.Fatalf("文書作成 = %d, %v", writes, err)
	}

	writes, err = projection.ApplyBatch(1, []Event{{doc, 2, helpfulMarked}, {doc, 4, helpfulUnmarked}})
	if !errors.Is(err, ErrSequence) || writes != 0 || projection.position != 1 ||
		projection.rows[doc] != (DocumentView{0, 1}) {
		t.Fatalf("壊れたバッチ後 = %d, %v, %+v", writes, err, projection)
	}
	writes, err = projection.ApplyBatch(1, []Event{
		{doc, 2, helpfulMarked}, {doc, 3, helpfulMarked}, {doc, 4, helpfulUnmarked},
	})
	if err != nil || writes != 1 || projection.position != 4 ||
		projection.rows[doc] != (DocumentView{1, 4}) {
		t.Fatalf("追いつき後 = %d, %v, %+v", writes, err, projection)
	}
	if _, err := projection.ApplyBatch(1, nil); !errors.Is(err, ErrPosition) {
		t.Fatalf("確定済み位置からの再配信 = %v", err)
	}
}
