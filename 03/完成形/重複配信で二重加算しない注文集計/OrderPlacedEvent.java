package org.example.cqrsesbooksamples.chapter03._66;

import java.math.BigDecimal;

// ▶ 月別集計に必要な注文月と金額を運ぶ。再配信の判定には eventId を使う
public class OrderPlacedEvent {
    private final String eventId;
    private final String orderId;
    private final String orderMonth;
    private final BigDecimal amount;

    public OrderPlacedEvent(String eventId, String orderId, String orderMonth, BigDecimal amount) {
        this.eventId = eventId;
        this.orderId = orderId;
        this.orderMonth = orderMonth;
        this.amount = amount;
    }

    public String eventId() { return eventId; }
    public String orderId() { return orderId; }
    public String orderMonth() { return orderMonth; }
    public BigDecimal amount() { return amount; }
}
