// 紙面照合: 6.11
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ カードの承認を受けた支払いに、完了の判断を依頼する
// ▶ @Component：Spring がカード承認後のハンドラを管理し、CommandGateway を渡す
@Component
public record PaymentProcessCompleteHandler(CommandGateway commandGateway) {
    // ▶ @DisallowReplay：再生時は Axon がこのメソッドを呼ばず、カード承認後の完了依頼の再送を防ぐ
    @DisallowReplay
    // ▶ @EventHandler：Axon が CreditAcceptedEvent を配信すると呼ばれ、支払いの完了を依頼する
    @EventHandler
    public void on(CreditAcceptedEvent event) {
        commandGateway.send(new CompletePaymentProcessCommand(event.paymentProcessId()));
    }
}
