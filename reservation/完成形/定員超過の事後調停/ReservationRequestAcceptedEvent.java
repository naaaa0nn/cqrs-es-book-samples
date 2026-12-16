// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 席を確保した仮予約が受理された事実。サーガは受理を確認して終了する
public record ReservationRequestAcceptedEvent(String reservationId) implements ReservationEvent {}
