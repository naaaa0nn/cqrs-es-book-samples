// 紙面照合: 9.5

package org.example.cqrsesbooksamples.chapter09._01.application;

import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.*;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationRequestedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// ▶ 予約のコマンドを業務判断に渡し、決まった事実を Axon で記録する
// ▶ @Aggregate：Axon が予約集約の受け口を登録し、履歴から復元する
@Aggregate
public class ReservationAggregateAdapter {

    // ▶ @AggregateIdentifier：Axon が集約の ID として reservationId を使い、予約の履歴を特定する
    @AggregateIdentifier
    private String reservationId;
    private Reservation reservation;

    // ▶ Axon が予約を履歴から戻すとき、まず空の集約を作るために使う
    protected ReservationAggregateAdapter() {}

    // ▶ @CommandHandler：RequestReservationCommand が届くと Axon がこのコンストラクタで仮予約を作る
    @CommandHandler
    public ReservationAggregateAdapter(RequestReservationCommand command) {
        // ▶ 申込はコンストラクタを抜けた直後に状態へ反映され、保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(
            Reservation.request(command.reservationId(), command.participantId(), command.slotId())
        );
    }

    // ▶ @CommandHandler：Axon が受理のコマンドを受け、復元した仮予約でこの処理を呼ぶ
    @CommandHandler
    public RequestTransitionResult handle(AcceptReservationRequestCommand command) {
        var event = reservation.acceptRequest();
        // ▶ 取消が先なら受理せず、席を返す判断に使える結果を返す
        if (event.isEmpty()) {
            return RequestTransitionResult.ALREADY_CANCELLED;
        }
        AggregateLifecycle.apply(event.get());
        return RequestTransitionResult.APPLIED;
    }

    // ▶ @CommandHandler：Axon が申込失敗のコマンドを受け、復元した仮予約でこの処理を呼ぶ
    @CommandHandler
    public RequestTransitionResult handle(FailReservationRequestCommand command) {
        var event = reservation.failRequest(command.reason());
        // ▶ 取消が先なら失敗を追記せず、先に終わっていたことをサーガに返す
        if (event.isEmpty()) {
            return RequestTransitionResult.ALREADY_CANCELLED;
        }
        AggregateLifecycle.apply(event.get());
        return RequestTransitionResult.APPLIED;
    }

    // ▶ @CommandHandler：Axon が承認コマンドを受け、復元した予約でこの処理を呼ぶ
    @CommandHandler
    public void handle(ApproveReservationCommand command) {
        AggregateLifecycle.apply(reservation.approve(command.approvedBy()));
    }

    // ▶ @CommandHandler：Axon が却下コマンドを受け、復元した予約でこの処理を呼ぶ
    @CommandHandler
    public void handle(RejectReservationCommand command) {
        AggregateLifecycle.apply(reservation.reject(command.rejectedBy(), command.reason()));
    }

    // ▶ @CommandHandler：Axon が通常の取消コマンドを受け、復元した予約でこの処理を呼ぶ
    @CommandHandler
    public void handle(CancelReservationCommand command) {
        AggregateLifecycle.apply(reservation.cancel(command.reason()));
    }

    // ▶ @CommandHandler：Axon が定員超過の取消コマンドを受け、復元した予約でこの処理を呼ぶ
    @CommandHandler
    public void handle(CancelOverbookedReservationCommand command) {
        reservation.cancelOverbooked(command.reason()).ifPresent(AggregateLifecycle::apply);
    }

    // ▶ @CommandHandler：Axon が完了コマンドを受け、復元した予約でこの処理を呼ぶ
    @CommandHandler
    public void handle(CompleteReservationCommand command) {
        AggregateLifecycle.apply(reservation.complete());
    }

    // ▶ @EventSourcingHandler：予約の事実の新規適用時と履歴からの復元時に Axon が呼び、状態に反映する
    @EventSourcingHandler
    public void on(ReservationEvent event) {
        if (event instanceof ReservationRequestedEvent e) {
            this.reservationId = e.reservationId();
            this.reservation = Reservation.from(e);
        } else {
            this.reservation = reservation.applyEvent(event);
        }
    }
}
