package org.example.cqrsesbooksamples.chapter08._15;

// ▶ 注文の決済が完了した事実。注文概要の支払済み表示に使う
public record PaymentCompletedEvent(String orderId) {}
