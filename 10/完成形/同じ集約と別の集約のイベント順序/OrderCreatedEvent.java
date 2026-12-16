package org.example.cqrsesbooksamples.chapter10._03;

// ▶ 注文が作成された事実。後続の更新と同じ型の注文 ID を持つ
public record OrderCreatedEvent(OrderId orderId) {}
