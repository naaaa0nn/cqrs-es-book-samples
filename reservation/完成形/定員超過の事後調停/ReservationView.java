package org.example.cqrsesbooksamples.chapter09._01.projection;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 申込者が予約 ID で確認できる、枠・参加者・進行状態を持つ照会行
// ▶ @Entity：JPA が予約の照会行を永続化する
@Entity
// ▶ @Table：JPA が予約の照会行を対応付ける表を reservation_view に指定する
@Table(name = "reservation_view")
public class ReservationView {
    // ▶ @Id：JPA が reservationId を予約照会行の主キーとして使う
    @Id
    private String reservationId;
    private String slotId;
    private String participantId;
    private String status;

    // ▶ JPA が予約の照会行を読み戻すとき、まず空の行オブジェクトを作るために使う
    protected ReservationView() {}

    public ReservationView(String reservationId, String slotId, String participantId, String status) {
        this.reservationId = reservationId;
        this.slotId = slotId;
        this.participantId = participantId;
        this.status = status;
    }

    public String getReservationId() { return reservationId; }
    public String getSlotId() { return slotId; }
    public String getParticipantId() { return participantId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
