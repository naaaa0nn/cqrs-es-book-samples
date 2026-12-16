// 紙面照合: 7.13
package org.example.cqrsesbooksamples.chapter07._15;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.EventHandler;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07.support.PaymentMethod;
import org.example.cqrsesbooksamples.chapter07.support.RequestBankTransferCommand;
import org.springframework.stereotype.Component;


// ▶ 振込で受け付けた支払いだけを、振込の手配につなぐ担当
// ▶ @Component：Spring が振込担当を生成し、Axon が購読に使えるようにする
@Component
public class BankTransferHandler {
    private final CommandGateway commandGateway;

    public BankTransferHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @EventHandler：支払い受付を購読し、振込なら手配を依頼する
    @EventHandler
    public void on(PaymentProcessAcceptedEvent event) {
        if (event.paymentMethod() == PaymentMethod.BANK_TRANSFER) {
            commandGateway.send(new RequestBankTransferCommand(
                event.paymentProcessId(),
                event.accountId(),
                event.amount()));
        }
    }
}
