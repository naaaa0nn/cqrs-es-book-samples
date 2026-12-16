package org.example.cqrsesbooksamples.chapter08._21;

// ▶ 指定した注文 ID と金額で、新しい注文を作る依頼
public record CreateOrderCommand(String orderId, int amount) {}
