// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 確定済みの予約を完了に進める依頼
// ▶ @TargetAggregateIdentifier：Axon が reservationId を使い、完了させる予約集約を特定する
public record CompleteReservationCommand(@TargetAggregateIdentifier String reservationId) {}
