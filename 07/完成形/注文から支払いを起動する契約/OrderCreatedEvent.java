package org.example.cqrsesbooksamples.chapter07._16;

// ▶ 注文側で注文が作成された事実。注文 ID と注文の種別を伝える
public class OrderCreatedEvent {
    private final String orderId;
    private final OrderType orderType;

    public OrderCreatedEvent(String orderId, OrderType orderType) {
        this.orderId = orderId;
        this.orderType = orderType;
    }

    public String getOrderId() {
        return orderId;
    }

    public OrderType getOrderType() {
        return orderType;
    }
}
