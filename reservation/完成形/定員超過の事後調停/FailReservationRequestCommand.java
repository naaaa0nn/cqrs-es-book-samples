// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 席を確保できなかった仮予約を、理由付きで失敗にする依頼
// ▶ @TargetAggregateIdentifier：Axon が reservationId を使い、失敗にする予約集約を特定する
public record FailReservationRequestCommand(@TargetAggregateIdentifier String reservationId, String reason) {}
