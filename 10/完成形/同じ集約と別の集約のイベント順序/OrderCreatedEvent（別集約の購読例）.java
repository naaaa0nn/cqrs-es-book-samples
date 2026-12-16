package org.example.cqrsesbooksamples.chapter10._01;

// ▶ 注文を作った事実。別集約の支払い処理済みイベントと同じ注文 ID を持てる
public record OrderCreatedEvent(String orderId) {}
