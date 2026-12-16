// 紙面照合: 9.7

package org.example.cqrsesbooksamples.chapter09._01.domain.slot;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 指定の予約が確保した席を予約枠に返す依頼
// ▶ @TargetAggregateIdentifier：Axon が slotId を使い、席を返す枠集約を特定する
public record ReleaseSlotCommand(@TargetAggregateIdentifier String slotId, String reservationId) {}
