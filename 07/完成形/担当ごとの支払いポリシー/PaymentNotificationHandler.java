// 紙面照合: 7.13
package org.example.cqrsesbooksamples.chapter07._15;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.EventHandler;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessCompletedEvent;
import org.example.cqrsesbooksamples.chapter07.support.SendPaymentCompletionNotificationCommand;
import org.springframework.stereotype.Component;


// ▶ 支払いが終わった事実を、利用者への通知依頼につなぐ担当
// ▶ @Component：Spring が通知担当を生成し、Axon が購読に使えるようにする
@Component
public class PaymentNotificationHandler {
    private final CommandGateway commandGateway;

    public PaymentNotificationHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @EventHandler：支払い完了を購読し、同じ支払いの完了通知を依頼する
    @EventHandler
    public void on(PaymentProcessCompletedEvent event) {
        commandGateway.send(new SendPaymentCompletionNotificationCommand(
            event.paymentProcessId()));
    }
}
