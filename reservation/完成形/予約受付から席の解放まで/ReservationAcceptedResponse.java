package org.example.cqrsesbooksamples.chapter09._20;

// ▶ HTTP の受付で発行した予約 ID。申込者がその後の状態照会に使う
public record ReservationAcceptedResponse(String reservationId) {}
