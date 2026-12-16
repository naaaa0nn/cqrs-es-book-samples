// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 枠確保済みの予約が却下された事実。枠 ID を使って確保した席を返せる
public record ReservationRejectedEvent(String reservationId, String slotId, String rejectedBy, String reason) implements ReservationEvent {}
