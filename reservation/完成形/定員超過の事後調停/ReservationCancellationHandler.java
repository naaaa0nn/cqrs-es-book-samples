// 削除済み（旧 9.14）
package org.example.cqrsesbooksamples.chapter09._01.application;

import org.example.cqrsesbooksamples.chapter09._01.domain.slot.ReleaseSlotCommand;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationCancelledEvent;
import org.example.cqrsesbooksamples.chapter09._01.event.ReservationRejectedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 予約の取消や却下を、確保していた席を返す依頼につなぐ担当
// ▶ @Component：Spring が予約の取消・却下を受ける部品を管理する
@Component
// ▶ @ProcessingGroup：Axon が席の解放を依頼する購読を reservation-slot-release にまとめる
@ProcessingGroup("reservation-slot-release")
public class ReservationCancellationHandler {

    private final CommandGateway commandGateway;

    public ReservationCancellationHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @EventHandler：予約の取消を購読し、該当する枠に席の解放を依頼する
    @EventHandler
    public void on(ReservationCancelledEvent event) {
        // ▶ 解放コマンドの処理結果まで待って、取消イベントの処理を終える
        commandGateway.sendAndWait(
            new ReleaseSlotCommand(event.slotId(), event.reservationId()));
    }

    // 却下も確保済みの枠を解放する
    // ▶ @EventHandler：Axon が ReservationRejectedEvent を受け、この席の解放処理を呼ぶ
    @EventHandler
    public void on(ReservationRejectedEvent event) {
        commandGateway.sendAndWait(
            new ReleaseSlotCommand(event.slotId(), event.reservationId()));
    }
}
