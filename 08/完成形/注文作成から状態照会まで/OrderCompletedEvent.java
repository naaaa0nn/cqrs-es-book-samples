package org.example.cqrsesbooksamples.chapter08._21;

// ▶ 注文が完了した事実。注文状態を COMPLETED に進める入力になる
public record OrderCompletedEvent(String orderId) {
    public String getOrderId() {
        return orderId;
    }
}
