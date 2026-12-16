// 削除済み（旧 9.7）
package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 予約が占めていた席を枠へ返した事実。残席の投影に反映できる
public record SlotReleasedEvent(String slotId, String reservationId) implements ReservationSlotEvent {}
