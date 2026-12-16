// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 参加者と希望枠が記録され、予約が仮予約として始まった事実
public record ReservationRequestedEvent(String reservationId, String participantId, String slotId) implements ReservationEvent {}
