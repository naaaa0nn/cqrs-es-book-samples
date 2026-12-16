package org.example.cqrsesbooksamples.chapter06._10;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// 削除済み（旧 6.11）
// ▶ 予約時刻に届いたイベントから、元の決済コマンドを再送する
// ▶ @Component：Spring が再送ハンドラを管理し、CommandGateway を渡す
@Component
public record CreditRetryExecutionHandler(CommandGateway commandGateway) {
    // ▶ @DisallowReplay：再生時は Axon がこのメソッドを呼ばず、決済依頼の再送を防ぐ
    @DisallowReplay
    // ▶ @EventHandler：Axon が ExternalRetryRequestedEvent を配信すると呼ばれ、決済依頼を再送する
    @EventHandler
    public void on(ExternalRetryRequestedEvent event) {
        commandGateway.send(event.command());
    }
}
