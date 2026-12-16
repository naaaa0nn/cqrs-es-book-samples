// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

// ▶ 予約の受理・失敗の指示で、状態を変えたか取消が先だったかを返す
public enum RequestTransitionResult {
    APPLIED,
    ALREADY_CANCELLED
}
