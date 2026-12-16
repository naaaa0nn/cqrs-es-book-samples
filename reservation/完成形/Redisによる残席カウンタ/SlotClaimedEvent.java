// 削除済み（旧 9.7）
package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 指定した予約がその枠で一席を確保した事実。予約の受理につなげられる
public record SlotClaimedEvent(String slotId, String reservationId) implements ReservationSlotEvent {}
