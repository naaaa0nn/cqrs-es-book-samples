package projection

import (
	"encoding/json"
	"fmt"
)

type input struct {
	kind     string
	revision int
	payload  string
	capacity int
}

type claim struct {
	quantity int
	audience string
}

// decodeClaim は形式 1 の区分を不明として、保存済みの確保を読み解きます。
func decodeClaim(event input) (claim, error) {
	var payload struct {
		Count    int    `json:"count"`
		Quantity int    `json:"quantity"`
		Audience string `json:"audience"`
	}
	if err := json.Unmarshal([]byte(event.payload), &payload); err != nil {
		return claim{}, err
	}
	switch event.revision {
	case 1:
		if payload.Count > 0 {
			return claim{quantity: payload.Count, audience: "unknown"}, nil
		}
	case 2:
		if payload.Quantity > 0 && (payload.Audience == "member" || payload.Audience == "guest") {
			return claim{quantity: payload.Quantity, audience: payload.Audience}, nil
		}
	}
	return claim{}, fmt.Errorf("席の確保を解釈できません（形式 %d）", event.revision)
}

type availability struct {
	remaining int
	member    int
	guest     int
	unknown   int
}

type checkpoint struct {
	generation int
	position   int
	view       availability
}

// NewCheckpoint は指定された世代の空の投影を処理位置 0 に置きます。
func NewCheckpoint(generation int) checkpoint {
	return checkpoint{generation: generation}
}

// catchUp は残席の投影だけを更新します。通知側は別の処理位置を持ちます。
func catchUp(history []input, saved checkpoint, generation int) (checkpoint, error) {
	if saved.generation != generation || saved.position < 0 || saved.position > len(history) {
		return saved, fmt.Errorf("投影の世代または処理位置が一致しません")
	}
	for _, event := range history[saved.position:] {
		next := saved
		switch event.kind {
		case "slot-created":
			next.view.remaining = event.capacity
		case "seat-claimed":
			seats, err := decodeClaim(event)
			if err != nil {
				return saved, fmt.Errorf("全体位置 %d: %w", saved.position+1, err)
			}
			next.view.remaining -= seats.quantity
			if generation == 2 {
				switch seats.audience {
				case "member":
					next.view.member += seats.quantity
				case "guest":
					next.view.guest += seats.quantity
				case "unknown":
					next.view.unknown += seats.quantity
				}
			}
		case "reservation-requested", "reservation-accepted", "reservation-approved":
			// 予約の段階だけが変わるので、残席は変えません。
		default:
			return saved, fmt.Errorf("全体位置 %d: 不明な出来事 %q", saved.position+1, event.kind)
		}
		next.position++
		saved = next
	}
	return saved, nil
}

// selectView は新版が安全な区切りと旧版の処理位置の両方に達したら照会先を切り替えます。
func selectView(active, candidate checkpoint, boundary int) checkpoint {
	if candidate.position < boundary || candidate.position < active.position {
		return active
	}
	return candidate
}
