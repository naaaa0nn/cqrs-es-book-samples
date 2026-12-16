package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 注文 ID と金額を渡して決済の実行を依頼する
public record ProcessPaymentCommand(String orderId, int amount) {}
