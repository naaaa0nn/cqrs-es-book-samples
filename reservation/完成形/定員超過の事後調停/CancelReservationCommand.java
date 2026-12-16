// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 理由を添えて、指定した予約の取消を依頼する
// ▶ @TargetAggregateIdentifier：Axon が reservationId を使い、取り消す予約集約を特定する
public record CancelReservationCommand(@TargetAggregateIdentifier String reservationId, String reason) {}
