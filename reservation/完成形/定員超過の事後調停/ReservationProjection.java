// 紙面照合: 9.13

package org.example.cqrsesbooksamples.chapter09._01.projection;

import org.example.cqrsesbooksamples.chapter09._01.event.*;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// ▶ 予約と枠の二種類の履歴から、予約状態と残席の照会行を作る
// ▶ @Component：Spring が予約状態と残席を更新する投影を管理する
@Component
// ▶ @ProcessingGroup：Axon が予約と枠の購読を reservation-projection にまとめる
@ProcessingGroup("reservation-projection")
// ▶ @Order：同じプロセッサ内の順番を指定し、優先度 1 の残席投影を調停より先にする
@Order(1)
public class ReservationProjection {

    private final SlotAvailabilityRepository slotAvailabilityRepository;
    private final ReservationViewRepository reservationViewRepository;

    public ReservationProjection(SlotAvailabilityRepository slotAvailabilityRepository, ReservationViewRepository reservationViewRepository) {
        this.slotAvailabilityRepository = slotAvailabilityRepository;
        this.reservationViewRepository = reservationViewRepository;
    }

    // ▶ @ResetHandler：Axon が再生の準備時にこの処理を呼び、予約と残席の投影行を消す
    @ResetHandler
    public void reset() {
        reservationViewRepository.deleteAllInBatch();
        slotAvailabilityRepository.deleteAllInBatch();
    }

    // ▶ @EventHandler：枠作成を購読し、定員を残席の初期値にする
    @EventHandler
    public void on(ReservationSlotCreatedEvent event) {
        slotAvailabilityRepository.save(new SlotAvailability(event.slotId(), event.slotDate(), event.capacity(), event.capacity()));
    }

    // ▶ @EventHandler：席の確保を購読し、対象枠の残席を一つ減らす
    @EventHandler
    public void on(SlotClaimedEvent event) {
        slotAvailabilityRepository.decrementRemaining(event.slotId());
    }

    // ▶ @EventHandler：席の解放を購読し、対象枠の残席を一つ戻す
    @EventHandler
    public void on(SlotReleasedEvent event) {
        slotAvailabilityRepository.incrementRemaining(event.slotId());
    }

    // ▶ @EventHandler：申込を購読し、照会行を TENTATIVE で作る
    @EventHandler
    public void on(ReservationRequestedEvent event) {
        reservationViewRepository.save(new ReservationView(event.reservationId(), event.slotId(), event.participantId(), "TENTATIVE"));
    }

    // ▶ @EventHandler：申込の受理を購読し、照会状態を SLOT_SECURED に進める
    @EventHandler
    public void on(ReservationRequestAcceptedEvent event) {
        reservationViewRepository.updateStatus(event.reservationId(), "SLOT_SECURED");
    }

    // ▶ @EventHandler：席の確保失敗による申込失敗を購読し、照会状態を FAILED にする
    @EventHandler
    public void on(ReservationRequestFailedEvent event) {
        reservationViewRepository.updateStatus(event.reservationId(), "FAILED");
    }

    // ▶ @EventHandler：承認を購読し、照会状態を CONFIRMED に進める
    @EventHandler
    public void on(ReservationApprovedEvent event) {
        reservationViewRepository.updateStatus(event.reservationId(), "CONFIRMED");
    }

    // ▶ @EventHandler：却下を購読し、照会状態を REJECTED にする
    @EventHandler
    public void on(ReservationRejectedEvent event) {
        reservationViewRepository.updateStatus(event.reservationId(), "REJECTED");
    }

    // ▶ @EventHandler：取消を購読し、照会状態を CANCELLED にする
    @EventHandler
    public void on(ReservationCancelledEvent event) {
        reservationViewRepository.updateStatus(event.reservationId(), "CANCELLED");
    }

    // ▶ @EventHandler：完了を購読し、照会状態を COMPLETED に進める
    @EventHandler
    public void on(ReservationCompletedEvent event) {
        reservationViewRepository.updateStatus(event.reservationId(), "COMPLETED");
    }

    // ▶ @EventHandler：超過の調停が必要な事実を購読し、照会で要調停と分かるようにする
    @EventHandler
    public void on(OverbookingResolutionRequiredEvent event) {
        reservationViewRepository.updateStatus(event.reservationId(), "COMPLETED_REQUIRES_RECONCILIATION");
    }
}
