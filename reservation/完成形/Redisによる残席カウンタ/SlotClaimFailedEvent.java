// 削除済み（旧 9.7）
package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 指定した予約がその枠の席を確保できなかった事実
public record SlotClaimFailedEvent(String slotId, String reservationId) implements ReservationSlotEvent {}
