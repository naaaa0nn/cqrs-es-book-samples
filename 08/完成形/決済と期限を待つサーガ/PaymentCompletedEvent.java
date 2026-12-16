package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 注文の決済が成功した事実。サーガが出荷を依頼する根拠になる
public record PaymentCompletedEvent(String orderId) {}
