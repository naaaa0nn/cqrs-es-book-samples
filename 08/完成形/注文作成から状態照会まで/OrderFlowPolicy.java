package org.example.cqrsesbooksamples.chapter08._21;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 注文の事実を購読し、同じ注文に後続コマンドを送る担当
/**
 * 注文フローを進めるポリシー。
 * 注文作成で支払いを要求し、支払い完了で注文を確定する。
 */
// ▶ @Component：Spring が注文進行ポリシーを管理する
@Component
// ▶ @ProcessingGroup：Axon がこのポリシーの購読を order-flow の処理グループに加える
@ProcessingGroup("order-flow")
public class OrderFlowPolicy {
    private final CommandGateway commandGateway;

    public OrderFlowPolicy(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @EventHandler：注文作成を購読し、注文 ID と金額で支払い処理を依頼する
    @EventHandler
    public void on(OrderCreatedEvent event) {
        commandGateway.send(new ProcessPaymentCommand(event.getOrderId(), event.getAmount()));
    }

    // ▶ @EventHandler：支払い処理済みを購読し、同じ注文の完了を依頼する
    @EventHandler
    public void on(PaymentProcessedEvent event) {
        commandGateway.send(new CompleteOrderCommand(event.getOrderId()));
    }
}
