// 紙面照合: 6.5
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 支払い受付後、カードを選んだ依頼だけをカード決済サービスにつなぐ
// ▶ @Component：Spring がカード決済の依頼ハンドラを管理し、CommandGateway を渡す
@Component
public record PaymentProcessCreditPaymentHandler(CommandGateway commandGateway) {
    // ▶ @DisallowReplay：再生時は Axon がこのメソッドを呼ばず、カード決済の再実行を防ぐ
    @DisallowReplay
    // ▶ @EventHandler：Axon が PaymentProcessAcceptedEvent を配信すると呼ばれ、カード決済なら依頼を送る
    @EventHandler
    public void on(PaymentProcessAcceptedEvent event) {
        if (event.paymentMethod() == PaymentMethod.CREDIT) {
            commandGateway.send(new ExecuteCreditPaymentCommand(event.paymentProcessId(), event.accountId(), event.amount()));
        }
    }
}
