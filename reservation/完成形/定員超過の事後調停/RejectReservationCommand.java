// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 枠確保済みの予約を、却下した人と理由を添えて取り下げる依頼
// ▶ @TargetAggregateIdentifier：Axon が reservationId を使い、却下する予約集約を特定する
public record RejectReservationCommand(@TargetAggregateIdentifier String reservationId, String rejectedBy, String reason) {}
