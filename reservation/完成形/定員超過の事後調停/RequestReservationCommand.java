// 紙面照合: 9.3

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 参加者と希望枠を指定して、新しい仮予約の作成を依頼する
public record RequestReservationCommand(
    // ▶ @TargetAggregateIdentifier：申込コマンドの対象となる予約の ID に reservationId を指定する
    @TargetAggregateIdentifier String reservationId,
    String participantId,
    String slotId
) {}
