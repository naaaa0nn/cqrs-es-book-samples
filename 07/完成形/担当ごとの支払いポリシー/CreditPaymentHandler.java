// 紙面照合: 7.13
package org.example.cqrsesbooksamples.chapter07._15;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.EventHandler;
import org.example.cqrsesbooksamples.chapter07._01.CreditAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07.support.CompletePaymentProcessCommand;
import org.example.cqrsesbooksamples.chapter07.support.ExecuteCreditPaymentCommand;
import org.example.cqrsesbooksamples.chapter07.support.PaymentMethod;
import org.springframework.stereotype.Component;


// ▶ カード決済の実行と、承認後の支払い完了をつなぐ担当
// ▶ @Component：Spring がカード担当を生成し、Axon が購読に使えるようにする
@Component
public class CreditPaymentHandler {
    private final CommandGateway commandGateway;

    public CreditPaymentHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @EventHandler：支払い受付を購読し、カードなら決済の実行を依頼する
    @EventHandler
    public void on(PaymentProcessAcceptedEvent event) {
        if (event.paymentMethod() == PaymentMethod.CREDIT) {
            commandGateway.send(new ExecuteCreditPaymentCommand(
                event.paymentProcessId(),
                event.accountId(),
                event.amount()));
        }
    }

    // ▶ @EventHandler：カード承認を購読し、その支払いの完了を依頼する
    @EventHandler
    public void on(CreditAcceptedEvent event) {
        commandGateway.send(new CompletePaymentProcessCommand(
            event.paymentProcessId()));
    }
}
