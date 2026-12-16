// 紙面照合: 6.16
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 支払い受付後、銀行振込を選んだ依頼だけを振込サービスにつなぐ
// ▶ @Component：Spring が振込の依頼ハンドラを管理し、CommandGateway を渡す
@Component
public record PaymentProcessStartBankTransferHandler(CommandGateway commandGateway) {
    // ▶ @DisallowReplay：再生時は Axon がこのメソッドを呼ばず、銀行への振込依頼の再送を防ぐ
    @DisallowReplay
    // ▶ @EventHandler：Axon が PaymentProcessAcceptedEvent を配信すると呼ばれ、銀行振込なら依頼を送る
    @EventHandler
    public void on(PaymentProcessAcceptedEvent event) {
        if (event.paymentMethod() == PaymentMethod.BANK_TRANSFER) {
            var command = new RequestBankTransferCommand(event.paymentProcessId(), event.accountId(), event.amount());
            commandGateway.send(command);
        }
    }
}
