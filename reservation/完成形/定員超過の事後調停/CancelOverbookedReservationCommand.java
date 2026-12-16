package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 定員超過の調停で、対象の予約を取り消すよう理由を添えて依頼する
public record CancelOverbookedReservationCommand(
    // ▶ @TargetAggregateIdentifier：Axon が reservationId を使い、定員超過の予約集約を特定する
    @TargetAggregateIdentifier String reservationId,
    String reason
) {}
