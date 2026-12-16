// 検証補助: 9.17

package org.example.cqrsesbooksamples.chapter09._20;

// ▶ HTTP の予約申込が受け取る、参加者と希望する予約枠の組
public record ReservationRequest(String participantId, String slotId) {
    // ▶ 参加者と枠を両方指定した入力だけを、受付キューへ渡せるようにする
    public ReservationRequest {
        if (participantId == null || participantId.isBlank()) {
            throw new IllegalArgumentException("参加者IDは必須です");
        }
        if (slotId == null || slotId.isBlank()) {
            throw new IllegalArgumentException("予約枠IDは必須です");
        }
    }
}
