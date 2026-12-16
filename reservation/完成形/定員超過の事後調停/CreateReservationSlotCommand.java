// 紙面照合: 9.7

package org.example.cqrsesbooksamples.chapter09._01.domain.slot;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;
import java.time.LocalTime;

// ▶ 指定した枠 ID・日時・定員で、新しい予約枠を作る依頼
public record CreateReservationSlotCommand(
    // ▶ @TargetAggregateIdentifier：作成コマンドの対象となる枠の ID に slotId を指定する
    @TargetAggregateIdentifier String slotId,
    LocalDate slotDate,
    LocalTime startTime,
    LocalTime endTime,
    int capacity
) {}
