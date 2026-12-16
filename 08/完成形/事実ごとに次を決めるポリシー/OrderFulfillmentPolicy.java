package org.example.cqrsesbooksamples.chapter08._07;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 支払いと在庫の事実から、それぞれ独立に次の依頼を出す担当
// ▶ @Component：Spring が注文履行ポリシーを管理する
@Component
public record OrderFulfillmentPolicy(CommandGateway commandGateway) {
    // ▶ @EventHandler：OrderPaidEvent を購読し、同じ注文の出荷手配を依頼する
    @EventHandler
    public void on(OrderPaidEvent event) {
        commandGateway.send(new InitiateShipmentCommand(event.orderId()));
    }

    // ▶ @EventHandler：InventoryReservedEvent を購読し、顧客への通知を依頼する
    @EventHandler
    public void on(InventoryReservedEvent event) {
        commandGateway.send(new NotifyCustomerCommand(event.orderId()));
    }
}
