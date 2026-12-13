package users

import (
	"errors"
	"testing"
)

// TestCurrentRuleWouldBreakReplay は現行ルールを反映に入れると、当時は認められた履歴の復元が止まることを確かめる。
func TestCurrentRuleWouldBreakReplay(t *testing.T) {
	history := []Event{
		{Kind: UserCreated, UserID: "u-1", Name: "ミナ"},
		{Kind: UserRenamed, UserID: "u-1", Name: "凛"},
	}
	user, err := Rehydrate(history)
	if err != nil {
		t.Fatal(err)
	}
	if name, found := Project(history); !found || name != "凛" {
		t.Fatalf("過去の名前 = %q, %v", name, found)
	}
	if err := user.Rename("凛"); !errors.Is(err, ErrInvalidInput) {
		t.Fatalf("新規の改名を判断した結果 = %v", err)
	}

	// 誤った apply の模型。反映の前に現行ルールを置くと過去の事実で止まる。
	applyWithValidation := func(user *User, event Event) error {
		if event.Kind == UserRenamed && !validName(event.Name) {
			return ErrInvalidInput
		}
		user.apply(event)
		return nil
	}
	broken := &User{}
	if err := applyWithValidation(broken, history[0]); err != nil {
		t.Fatal(err)
	}
	if err := applyWithValidation(broken, history[1]); !errors.Is(err, ErrInvalidInput) {
		t.Fatalf("現行ルールで審査し直した結果 = %v", err)
	}
	if broken.version != 1 || user.version != 2 || len(user.pending) != 0 {
		t.Fatalf("壊れた復元と正常な復元の版 = %d, %d、未保存 = %v", broken.version, user.version, user.pending)
	}
}

// TestStateStoreLoadsCurrentRowWithNoCreationEvent は作成イベントがなくても現在行を読んで判断と保存ができることを確かめる。
func TestStateStoreLoadsCurrentRowWithNoCreationEvent(t *testing.T) {
	store := NewStateStore(CurrentUser{ID: "u-1", Name: "ミナ", Version: 7})
	if err := store.Delete("u-1"); err != nil {
		t.Fatal(err)
	}
	row, err := store.Load("u-1")
	if err != nil || !row.Deleted || row.Version != 8 {
		t.Fatalf("現在行 = %+v, %v", row, err)
	}
	want := Event{Kind: UserDeleted, UserID: "u-1"}
	if len(store.events) != 1 || store.events[0] != want {
		t.Fatalf("削除の記録 = %v", store.events)
	}
}
