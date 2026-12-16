// 紙面照合: 3.50
package org.example.cqrsesbooksamples.chapter03._67;

import org.axonframework.eventhandling.EventHandler;

// ▶ 注文が成立したら宛先と金額を外部へ渡し、同じ注文には同じキーを付ける
public class OrderNotificationHandler {
    private final ExternalApiClient externalApiClient;

    public OrderNotificationHandler(ExternalApiClient externalApiClient) {
        this.externalApiClient = externalApiClient;
    }


    // ▶ @EventHandler：Axon が OrderPlacedEvent の購読時にこのメソッドを呼び、通知を依頼する
    @EventHandler
    public void on(OrderPlacedEvent event) {
        // べき等性キーを使用して外部APIを呼び出す
        externalApiClient.notifyOrder(
            event.orderId(),  // べき等性キー
            event.customerEmail(),
            event.amount()
        );
    }
}
