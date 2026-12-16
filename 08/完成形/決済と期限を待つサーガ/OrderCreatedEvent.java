package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 注文が作られた事実。決済依頼に必要な注文 ID と金額を伝える
public record OrderCreatedEvent(String orderId, int amount) {}
