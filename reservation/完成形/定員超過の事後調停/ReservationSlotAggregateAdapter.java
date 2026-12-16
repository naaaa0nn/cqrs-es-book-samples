// 紙面照合: 9.8

package org.example.cqrsesbooksamples.chapter09._01.application;

import org.example.cqrsesbooksamples.chapter09._01.domain.slot.*;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationSlotCreatedEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationSlotEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.SlotClaimedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// ▶ 枠の作成と席の確保・解放を受け、判断結果を事実として記録する
// ▶ @Aggregate：Axon が枠集約の受け口を登録し、履歴から復元する
@Aggregate
public class ReservationSlotAggregateAdapter {

    // ▶ @AggregateIdentifier：Axon が集約の ID として slotId を使い、予約枠の履歴を特定する
    @AggregateIdentifier
    private String slotId;
    private ReservationSlot slot;

    // ▶ Axon が予約枠を履歴から戻すとき、まず空の集約を作るために使う
    protected ReservationSlotAggregateAdapter() {}

    // ▶ @CommandHandler：CreateReservationSlotCommand が届くと Axon がこのコンストラクタで予約枠を作る
    @CommandHandler
    public ReservationSlotAggregateAdapter(CreateReservationSlotCommand command) {
        // ▶ 枠作成はコンストラクタを抜けた直後に状態へ反映され、保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(
            ReservationSlot.create(
                command.slotId(),
                command.slotDate(),
                new TimeRange(command.startTime(), command.endTime()),
                command.capacity()
            )
        );
    }

    // ▶ @CommandHandler：Axon が ClaimSlotCommand を受け、復元した枠でこの処理を呼ぶ
    @CommandHandler
    public ClaimSlotResult handle(ClaimSlotCommand command) {
        var event = slot.claimSlot(command.reservationId());
        // ▶ 同じ予約からの再依頼には確保済みと返す。サーガはその結果で予約の受理を依頼できる
        if (event.isEmpty()) {
            return ClaimSlotResult.ALREADY_CLAIMED;
        }
        AggregateLifecycle.apply(event.get());
        return event.get() instanceof SlotClaimedEvent
            ? ClaimSlotResult.CLAIMED
            : ClaimSlotResult.FULL;
    }

    // ▶ @CommandHandler：Axon が ReleaseSlotCommand を受け、復元した枠でこの処理を呼ぶ
    @CommandHandler
    public ReleaseSlotResult handle(ReleaseSlotCommand command) {
        var event = slot.releaseSlot(command.reservationId());
        // ▶ 席を持たない予約の解放依頼は、新しい解放の事実を作らない
        if (event.isEmpty()) {
            return ReleaseSlotResult.NOT_HELD;
        }
        AggregateLifecycle.apply(event.get());
        return ReleaseSlotResult.RELEASED;
    }

    // ▶ @EventSourcingHandler：枠の事実の新規適用時と履歴からの復元時に Axon が呼び、状態に反映する
    @EventSourcingHandler
    public void on(ReservationSlotEvent event) {
        if (event instanceof ReservationSlotCreatedEvent e) {
            this.slotId = e.slotId();
            this.slot = ReservationSlot.from(e);
        } else {
            this.slot = slot.applyEvent(event);
        }
    }
}
