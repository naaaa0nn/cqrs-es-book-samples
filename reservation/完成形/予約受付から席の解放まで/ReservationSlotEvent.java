// 削除済み（旧 9.7）
package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 枠の作成・確保・確保失敗・解放を、列挙した四つの事実に限定する
public sealed interface ReservationSlotEvent permits
        ReservationSlotCreatedEvent,
        SlotClaimedEvent,
        SlotClaimFailedEvent,
        SlotReleasedEvent {}
