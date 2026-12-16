package org.example.cqrsesbooksamples.chapter10._03;

// ▶ 注文 ID が示す既存の注文に更新が行われた事実
public record OrderUpdatedEvent(OrderId orderId) {}
