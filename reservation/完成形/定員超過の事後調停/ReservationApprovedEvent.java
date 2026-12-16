// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 枠確保済みの予約が承認され、確定に進んだ事実。承認者も伝える
public record ReservationApprovedEvent(String reservationId, String approvedBy) implements ReservationEvent {}
