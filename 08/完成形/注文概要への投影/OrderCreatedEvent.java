package org.example.cqrsesbooksamples.chapter08._15;

// ▶ 注文概要を作る起点となる事実。注文 ID と金額を伝える
public record OrderCreatedEvent(String orderId, int amount) {}
