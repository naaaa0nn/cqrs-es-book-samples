package operations

import (
	"bytes"
	"errors"
	"slices"
	"testing"
)

func drain(t *testing.T, processor *Processor, segment int) {
	t.Helper()
	for {
		moved, err := processor.Step(segment)
		if err != nil {
			t.Fatal(err)
		}
		if !moved {
			return
		}
	}
}

// TestSplitAndReplay は分割後も処理位置を引き継ぎ、先頭からの再生でも同じ投影ができることを確かめる。
func TestSplitAndReplay(t *testing.T) {
	p := NewProcessor()
	p.Append(StockAdded{ProductID: 2, Quantity: 5})
	drain(t, p, 0)
	p.Split()
	if got := p.Positions(); !slices.Equal(got, []int{1, 1}) {
		t.Fatalf("分割直後の位置 = %v", got)
	}
	p.Append(StockAdded{ProductID: 3, Quantity: 4})
	p.Append(StockAdded{ProductID: 2, Quantity: 1})
	drain(t, p, 1)
	drain(t, p, 0)
	if got := p.Positions(); !slices.Equal(got, []int{3, 3}) {
		t.Fatalf("追いついた位置 = %v", got)
	}
	if p.Quantity(2) != 6 || p.Quantity(3) != 4 {
		t.Fatalf("分割後の数量 = %d, %d", p.Quantity(2), p.Quantity(3))
	}

	p.Reset()
	drain(t, p, 0)
	drain(t, p, 1)
	if p.Quantity(2) != 6 || p.Quantity(3) != 4 {
		t.Fatalf("再生後の数量 = %d, %d", p.Quantity(2), p.Quantity(3))
	}
}

// TestFailureLeavesTokenAtSameEvent は投影が失敗したイベントを飛び越さず、数量も変えないことを確かめる。
func TestFailureLeavesTokenAtSameEvent(t *testing.T) {
	p := NewProcessor()
	p.Append(StockAdded{ProductID: 2, Quantity: 5})
	p.Append(StockAdded{ProductID: 2, Quantity: -1})
	p.Append(StockAdded{ProductID: 2, Quantity: 4})
	if moved, err := p.Step(0); err != nil || !moved {
		t.Fatalf("初回 = %v, %v", moved, err)
	}
	for attempt := 0; attempt < 2; attempt++ {
		if moved, err := p.Step(0); moved || !errors.Is(err, ErrQuantity) {
			t.Fatalf("失敗した処理 = %v, %v", moved, err)
		}
		if p.Positions()[0] != 1 || p.Quantity(2) != 5 {
			t.Fatalf("失敗後の位置と数量 = %v, %d", p.Positions(), p.Quantity(2))
		}
	}
}

// TestErasingOneKeyLeavesHistoryAndOtherSubjectReadable は鍵消去後も暗号文が残り、別の主体の情報を読めることを確かめる。
func TestErasingOneKeyLeavesHistoryAndOtherSubjectReadable(t *testing.T) {
	// 乱数の代わりにテスト専用の固定バイトを渡す。
	random := append(bytes.Repeat([]byte{1}, 44), bytes.Repeat([]byte{2}, 44)...)
	vault := NewVault(bytes.NewReader(random))
	first, err := vault.Register("s-1", "アオ")
	if err != nil {
		t.Fatal(err)
	}
	second, err := vault.Register("s-2", "ミドリ")
	if err != nil {
		t.Fatal(err)
	}
	if name, err := vault.ReadName(first); name != "アオ" || err != nil {
		t.Fatalf("消去前の名前 = %q, %v", name, err)
	}
	saved := bytes.Clone(first.Ciphertext)
	vault.Erase("s-1")
	if _, err := vault.ReadName(first); !errors.Is(err, ErrKeyMissing) {
		t.Fatalf("消去後の読み出し = %v", err)
	}
	if first.SubjectID != "s-1" || !bytes.Equal(first.Ciphertext, saved) {
		t.Fatal("履歴が書き換わった")
	}
	if name, err := vault.ReadName(second); name != "ミドリ" || err != nil {
		t.Fatalf("別の主体の名前 = %q, %v", name, err)
	}
}
