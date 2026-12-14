package projection

import "fmt"

// catchUpNotifications は通知側の処理位置の次から承認を読みます。
func catchUpNotifications(history []input, position int, enqueue func(int) error) (int, error) {
	if position < 0 || position > len(history) {
		return position, fmt.Errorf("通知の処理位置が不正です")
	}
	for _, event := range history[position:] {
		next := position + 1
		if event.kind == "reservation-approved" {
			if err := enqueue(next); err != nil {
				return position, err
			}
		}
		position = next
	}
	return position, nil
}
