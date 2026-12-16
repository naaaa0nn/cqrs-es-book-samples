// 紙面照合: 6.18
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 着金を検知した事実を受け、対応する支払いの完了を依頼する
// ▶ @Component：Spring が着金後のハンドラを管理し、CommandGateway を渡す
@Component
public record BankTransferCompleteHandler(CommandGateway commandGateway) {
    // ▶ @DisallowReplay：再生時は Axon がこのメソッドを呼ばず、着金後の完了依頼の再送を防ぐ
    @DisallowReplay
    // ▶ @EventHandler：Axon が BankTransferDetectedEvent を配信すると呼ばれ、支払いの完了を依頼する
    @EventHandler
    public void on(BankTransferDetectedEvent event) {
        commandGateway.send(new CompletePaymentProcessCommand(event.paymentProcessId()));
    }
}
