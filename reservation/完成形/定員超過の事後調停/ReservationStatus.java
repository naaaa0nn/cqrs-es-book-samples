// 紙面照合: 9.1

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

// ▶ 予約が仮予約から確保・確定・完了・取消へ進む判断で使う状態
public enum ReservationStatus {
    TENTATIVE,
    SLOT_SECURED,
    CONFIRMED,
    COMPLETED,
    CANCELLED,
}
