// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 席を確保できた仮予約を、枠確保済みへ進める依頼
// ▶ @TargetAggregateIdentifier：Axon が reservationId を使い、受理する予約集約を特定する
public record AcceptReservationRequestCommand(@TargetAggregateIdentifier String reservationId) {}
