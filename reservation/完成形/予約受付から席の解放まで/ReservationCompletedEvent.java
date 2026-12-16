// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 確定済みだった予約を完了に進めた事実
public record ReservationCompletedEvent(String reservationId) implements ReservationEvent {}
