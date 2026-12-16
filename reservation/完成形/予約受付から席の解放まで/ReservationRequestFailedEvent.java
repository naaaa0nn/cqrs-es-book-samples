// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 席の確保に失敗し、その予約の申込を失敗にした事実
public record ReservationRequestFailedEvent(String reservationId, String slotId, String reason) implements ReservationEvent {}
