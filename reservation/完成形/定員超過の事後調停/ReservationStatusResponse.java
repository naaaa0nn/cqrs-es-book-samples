package org.example.cqrsesbooksamples.chapter09._20;

import org.example.cqrsesbooksamples.chapter09._01.projection.ReservationView;

// ▶ 予約の照会で依頼元に返す、枠・参加者・状態を含む応答
public record ReservationStatusResponse(
    String reservationId,
    String slotId,
    String participantId,
    String status
) {
    public static ReservationStatusResponse from(ReservationView view) {
        return new ReservationStatusResponse(
            view.getReservationId(),
            view.getSlotId(),
            view.getParticipantId(),
            view.getStatus());
    }
}
