// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 承認者を添え、枠確保済みの予約を確定する依頼
// ▶ @TargetAggregateIdentifier：Axon が reservationId を使い、承認する予約集約を特定する
public record ApproveReservationCommand(@TargetAggregateIdentifier String reservationId, String approvedBy) {}
