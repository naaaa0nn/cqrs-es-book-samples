package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// 削除済み（旧 6.17）
// ▶ 支払いの完了を受け、その支払いの通知を出すよう依頼する
// ▶ @Component：Spring が通知の依頼ハンドラを管理し、CommandGateway を渡す
@Component
public record PaymentProcessNotificationHandler(CommandGateway commandGateway) {
    // ▶ @DisallowReplay：再生時は Axon がこのメソッドを呼ばず、支払い完了通知の再送を防ぐ
    @DisallowReplay
    // ▶ @EventHandler：Axon が PaymentProcessCompletedEvent を配信すると呼ばれ、通知を依頼する
    @EventHandler
    public void on(PaymentProcessCompletedEvent event) {
        commandGateway.send(new SendPaymentCompletionNotificationCommand(event.paymentProcessId()));
    }
}
