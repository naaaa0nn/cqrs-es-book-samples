// 紙面照合: 9.7

package org.example.cqrsesbooksamples.chapter09._01.domain.slot;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 特定の予約のために、指定した枠で一席を確保する依頼
// ▶ @TargetAggregateIdentifier：Axon が slotId を使い、席を確保する枠集約を特定する
public record ClaimSlotCommand(@TargetAggregateIdentifier String slotId, String reservationId) {}
