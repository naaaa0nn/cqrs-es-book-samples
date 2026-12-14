package projection

import "testing"

func exampleHistory() []input {
	history := make([]input, 1000)
	for i := range history {
		history[i] = input{kind: "reservation-requested"}
	}
	history[0] = input{kind: "slot-created", capacity: 981}
	for i := 1; i < 981; i++ {
		history[i] = input{kind: "seat-claimed", revision: 2, payload: `{"quantity":1,"audience":"member"}`}
	}
	history[1] = input{kind: "seat-claimed", revision: 1, payload: `{"count":1}`}
	history[978] = input{kind: "reservation-requested"}
	history[980] = input{kind: "seat-claimed", revision: 2, payload: `{"quantity":1,"audience":"guest"}`}
	history[981] = input{kind: "reservation-accepted"}
	history[982] = input{kind: "reservation-approved"}
	return history
}

func project(t *testing.T, history []input, saved checkpoint, generation int) checkpoint {
	t.Helper()
	next, err := catchUp(history, saved, generation)
	if err != nil {
		t.Fatal(err)
	}
	return next
}

// TestRebuildAvailability は旧投影の再開と新投影の再構築を比べます。
func TestRebuildAvailability(t *testing.T) {
	history := exampleHistory()
	old980 := project(t, history[:980], NewCheckpoint(1), 1)
	if old980.view != (availability{remaining: 3}) {
		t.Fatalf("旧版、980 件時点 = %+v", old980)
	}
	if _, err := catchUp(history, old980, 2); err == nil {
		t.Fatal("旧版の残席と処理位置を新版に流用できた")
	}
	// 世代だけを書き替え、残席 3・処理位置 980 を新版に無理に引き継ぎます。
	wrongStart := old980
	wrongStart.generation = 2
	wrong := project(t, history, wrongStart, 2)
	if want := (availability{remaining: 2, guest: 1}); wrong.position != 1000 || wrong.view != want {
		t.Fatalf("流用後の処理位置と集計 = %+v、期待する誤集計 = %+v", wrong, want)
	}
	old1000 := project(t, history, old980, 1)
	new980 := project(t, history[:980], NewCheckpoint(2), 2)
	if new980.view != (availability{remaining: 3, member: 977, unknown: 1}) {
		t.Fatalf("新版、980 件時点 = %+v", new980)
	}
	if got := selectView(old1000, new980, 1000); got != old1000 {
		t.Fatalf("追いつく前に切り替わった: %+v", got)
	}
	new1000 := project(t, history, new980, 2)
	if got := selectView(old1000, new1000, 1000); got.position != 1000 || got.generation != 2 ||
		got.view != (availability{remaining: 2, member: 977, guest: 1, unknown: 1}) {
		t.Fatalf("切替後 = %+v", got)
	}
	if wrong.view == new1000.view {
		t.Fatalf("流用した内訳が先頭からの再構築と同じ: %+v", wrong.view)
	}
	// 同じ入力と処理位置では、再実行しても件数は変わらない。
	if got := project(t, history, new1000, 2); got != new1000 {
		t.Fatalf("末尾から再開した結果 = %+v", got)
	}
}

// TestUnreadableClaimStopsRebuild は区分を欠いた形式 2 で処理位置が止まることを確かめます。
func TestUnreadableClaimStopsRebuild(t *testing.T) {
	history := exampleHistory()
	history[980].payload = `{"quantity":1}`
	saved := project(t, history[:980], NewCheckpoint(2), 2)
	if got, err := catchUp(history, saved, 2); err == nil || got != saved {
		t.Fatalf("解釈失敗後 = %+v, err = %v", got, err)
	}
}

// TestRebuildDoesNotRewindNotifications は投影の再構築で承認の通知が増えないことを確かめます。
func TestRebuildDoesNotRewindNotifications(t *testing.T) {
	history := exampleHistory()
	var queued []int
	enqueue := func(position int) error {
		queued = append(queued, position)
		return nil
	}
	position, err := catchUpNotifications(history[:983], 0, enqueue)
	if err != nil || position != 983 || len(queued) != 1 || queued[0] != 983 {
		t.Fatalf("承認の通知 = %v、処理位置 = %d、err = %v", queued, position, err)
	}
	replacement := project(t, history, NewCheckpoint(2), 2)
	position, err = catchUpNotifications(history, position, enqueue)
	if err != nil || position != replacement.position || len(queued) != 1 {
		t.Fatalf("投影再構築後の通知 = %v、処理位置 = %d、err = %v", queued, position, err)
	}
}
