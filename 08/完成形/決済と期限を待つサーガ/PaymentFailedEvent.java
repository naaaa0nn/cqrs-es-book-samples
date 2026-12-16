package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 注文の決済が失敗した事実。在庫の解放と顧客通知の起点になる
public record PaymentFailedEvent(String orderId) {}
