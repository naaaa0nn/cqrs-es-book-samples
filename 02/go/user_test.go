package users_test

import (
	"errors"
	"slices"
	"testing"

	users "github.com/naaaa0nn/cqrs-es-book-samples/02/go"
	"github.com/naaaa0nn/cqrs-es-book-samples/02/go/application"
)

func newStore(t *testing.T) *users.Store {
	t.Helper()
	store := users.NewStore()
	user, err := users.CreateUser("u-1", "ミナ")
	if err != nil {
		t.Fatal(err)
	}
	if err := store.Save(user); err != nil {
		t.Fatal(err)
	}
	return store
}

// TestDeleteThroughUseCase はユースケースから削除でき、二重削除を拒否し、投影からも消えることを確かめる。
func TestDeleteThroughUseCase(t *testing.T) {
	store := newStore(t)
	if err := application.Delete(store, "u-1"); err != nil {
		t.Fatal(err)
	}
	if err := application.Delete(store, "u-1"); !errors.Is(err, users.ErrDeleted) {
		t.Fatalf("二重削除 = %v", err)
	}
	events := store.Events("u-1")
	want := []users.Event{
		{Kind: users.UserCreated, UserID: "u-1", Name: "ミナ"},
		{Kind: users.UserDeleted, UserID: "u-1"},
	}
	if !slices.Equal(events, want) {
		t.Fatalf("保存済みの列 = %v", events)
	}
	if _, found := users.Project(events); found {
		t.Fatal("削除済みのユーザが検索に出た")
	}
}

// TestConcurrentUpdatesOnlyOneAppends は同じ版から並行して判断した操作のうち、一方だけが追記できることを確かめる。
func TestConcurrentUpdatesOnlyOneAppends(t *testing.T) {
	store := newStore(t)
	a, err := store.Load("u-1")
	if err != nil {
		t.Fatal(err)
	}
	b, err := store.Load("u-1")
	if err != nil {
		t.Fatal(err)
	}
	if err := a.Rename("レナ"); err != nil {
		t.Fatal(err)
	}
	if err := b.Delete(); err != nil {
		t.Fatal(err)
	}
	results := make(chan error, 2)
	go func() { results <- store.Save(a) }()
	go func() { results <- store.Save(b) }()
	first, second := <-results, <-results
	if first != nil {
		first, second = second, first
	}
	if first != nil || !errors.Is(second, users.ErrConflict) {
		t.Fatalf("同時保存 = %v, %v", first, second)
	}
	if events := store.Events("u-1"); len(events) != 2 {
		t.Fatalf("保存済みの列 = %v", events)
	}
}
