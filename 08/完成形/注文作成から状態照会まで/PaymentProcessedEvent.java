package org.example.cqrsesbooksamples.chapter08._21;

// ▶ 注文の支払い処理を終えた事実。注文完了を依頼するきっかけになる
public record PaymentProcessedEvent(String orderId) {
    public String getOrderId() {
        return orderId;
    }
}
