// 紙面照合: 9.21
package org.example.cqrsesbooksamples.chapter09._24;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.CancelOverbookedReservationCommand;
import org.example.cqrsesbooksamples.chapter09._01.event.SlotClaimedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// ▶ 確保の結果が定員を超えたら、原因となった予約の取消を依頼する担当
// リードモデルの更新（@Order(1)）より後に走らせる
// ▶ @Component：Spring が定員超過を調停する部品を管理する
@Component
// ▶ @ProcessingGroup：Axon がこの調停を残席投影と同じ reservation-projection に加える
@ProcessingGroup("reservation-projection")
// ▶ @Order：同じプロセッサ内の順番を指定し、優先度 2 の調停を残席投影の更新後に行う
@Order(2)
public class OverbookingReconciliationHandler {

    private final SlotAvailabilityRepository slotAvailabilityRepository;
    private final CommandGateway commandGateway;

    public OverbookingReconciliationHandler(
            SlotAvailabilityRepository slotAvailabilityRepository,
            CommandGateway commandGateway) {
        this.slotAvailabilityRepository = slotAvailabilityRepository;
        this.commandGateway = commandGateway;
    }


    // リプレイ中は超過取消を送らない。
    // ▶ @DisallowReplay：履歴の再生ではこの購読メソッドの呼び出しを飛ばす
    @DisallowReplay
    // ▶ @EventHandler：席の確保を購読し、確保数と定員から取消が必要かを判断する
    @EventHandler
    public void on(SlotClaimedEvent event) {
        var claimed = slotAvailabilityRepository.countClaimed(event.slotId());
        var capacity = slotAvailabilityRepository.getCapacity(event.slotId());
        if (claimed > capacity) {
            // ▶ 対象の予約への取消依頼が処理されるまで待つ
            commandGateway.sendAndWait(
                new CancelOverbookedReservationCommand(
                    event.reservationId(), "定員超過のため取り消されました"));
        }
    }
}
