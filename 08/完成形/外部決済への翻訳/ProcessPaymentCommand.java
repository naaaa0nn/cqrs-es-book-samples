package org.example.cqrsesbooksamples.chapter08._18;

// ▶ 注文参照と金額を渡し、外部決済を依頼する
public record ProcessPaymentCommand(String orderId, int amount) {}
