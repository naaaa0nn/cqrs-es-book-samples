// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 予約が取り消された事実。席の解放に必要な枠 ID と取消理由を持つ
public record ReservationCancelledEvent(String reservationId, String slotId, String reason) implements ReservationEvent {}
