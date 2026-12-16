// 紙面照合: 9.9, 9.10, 9.11, 9.12

package org.example.cqrsesbooksamples.chapter09._01.application.saga;

import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.AcceptReservationRequestCommand;
import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.FailReservationRequestCommand;
import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.RequestTransitionResult;
import org.example.cqrsesbooksamples.chapter09._01.domain.slot.ClaimSlotCommand;
import org.example.cqrsesbooksamples.chapter09._01.domain.slot.ClaimSlotResult;
import org.example.cqrsesbooksamples.chapter09._01.domain.slot.ReleaseSlotCommand;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationCancelledEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationRequestAcceptedEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationRequestFailedEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationRequestedEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.SlotClaimedEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.SlotClaimFailedEvent;
import jakarta.inject.Inject;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;

// ▶ 席の確保を予約の受理につなぎ、取消が先なら確保した席を返すサーガ
// ▶ @Saga：Axon が席の確保と予約の受理をつなぐサーガとして登録する
@Saga
public class SlotClaimSaga {

    // ▶ 枠の返答を待っているか、予約へ結果を知らせたかを区別するサーガの状態
    private enum State { CLAIMING, CLAIMING_CANCELLED, ACCEPTING, FAILING }

    // ▶ @Inject：Spring が作成・復元時のサーガに CommandGateway を渡す
    @Inject
    private transient CommandGateway commandGateway;

    private String reservationId;
    private String slotId;
    private State state = State.CLAIMING;

    // ▶ @StartSaga：仮予約の申込に関連するサーガがなければ、Axon が新しく始める
    @StartSaga
    // ▶ @SagaEventHandler：Axon が申込の reservationId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "reservationId")
    public void on(ReservationRequestedEvent event) {
        this.reservationId = event.reservationId();
        this.slotId = event.slotId();
        // ▶ 申込とは別に、枠が出す確保結果も届くよう枠 ID を関連付ける
        SagaLifecycle.associateWith("slotId", event.slotId());

        ClaimSlotResult result = commandGateway.sendAndWait(
            new ClaimSlotCommand(slotId, reservationId));
        // ▶ 新規確保と満席は枠のイベントを待つ。確保済みならそのまま受理へ進む
        switch (result) {
            case CLAIMED, FULL -> { }
            case ALREADY_CLAIMED -> acceptReservation();
        }
    }


    // ▶ @SagaEventHandler：Axon が席を確保した枠の slotId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "slotId")
    public void on(SlotClaimedEvent event) {
        // ▶ 同じ枠を待つ別の予約の結果を、自分の結果として扱わない
        if (!event.reservationId().equals(this.reservationId)) return;
        switch (state) {
            case CLAIMING -> acceptReservation();
            case CLAIMING_CANCELLED, FAILING -> releaseSlotAndEnd();
            case ACCEPTING -> { /* 重複配信は無視 */ }
        }
    }

    // ▶ @SagaEventHandler：Axon が確保に失敗した枠の slotId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "slotId")
    public void on(SlotClaimFailedEvent event) {
        if (!event.reservationId().equals(this.reservationId)) return;
        switch (state) {
            case CLAIMING -> failReservation("予約枠に空きがありません");
            case CLAIMING_CANCELLED -> SagaLifecycle.end();
            case ACCEPTING, FAILING -> { /* 重複配信は無視 */ }
        }
    }


    // ▶ @EndSaga：申込受理の処理が終わると、Axon がこのサーガを終了する
    @EndSaga
    // ▶ @SagaEventHandler：Axon が受理された申込の reservationId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "reservationId")
    public void on(ReservationRequestAcceptedEvent event) {
    }

    // ▶ @EndSaga：申込失敗の処理が終わると、Axon がこのサーガを終了する
    @EndSaga
    // ▶ @SagaEventHandler：Axon が失敗した申込の reservationId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "reservationId")
    public void on(ReservationRequestFailedEvent event) {
    }

    // ▶ @SagaEventHandler：Axon が取消済みの reservationId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "reservationId")
    public void on(ReservationCancelledEvent event) {
        // ▶ 確保結果をまだ受けていない取消は覚えておき、席の結果と照合する
        switch (state) {
            case CLAIMING -> state = State.CLAIMING_CANCELLED;
            case CLAIMING_CANCELLED -> { /* 重複配信は無視 */ }
            case ACCEPTING -> releaseSlotAndEnd();
            case FAILING -> SagaLifecycle.end();
        }
    }


    // ▶ 予約への受理依頼の結果を待ち、受理された場合はその事実が届くのを待つ
    private void acceptReservation() {
        state = State.ACCEPTING;
        RequestTransitionResult result = commandGateway.sendAndWait(
            new AcceptReservationRequestCommand(reservationId));
        if (result == RequestTransitionResult.ALREADY_CANCELLED) {
            // 受理より先にキャンセルが成立していた。確保した枠を返してサガを終了する
            releaseSlotAndEnd();
        }
    }

    // ▶ 予約への失敗通知の結果を待ち、適用された場合は失敗の事実で終了する
    private void failReservation(String reason) {
        state = State.FAILING;
        RequestTransitionResult result = commandGateway.sendAndWait(
            new FailReservationRequestCommand(reservationId, reason));
        if (result == RequestTransitionResult.ALREADY_CANCELLED) {
            // 枠は確保できていないので、解放するものはない
            SagaLifecycle.end();
        }
    }

    // 解放が失敗したらここで例外が飛び、サガの更新とトークンの更新がロールバックされる。
    // 同じイベントが再処理されるので、解放されないままサガが終了することはない
    private void releaseSlotAndEnd() {
        commandGateway.sendAndWait(new ReleaseSlotCommand(slotId, reservationId));
        SagaLifecycle.end();
    }
}
