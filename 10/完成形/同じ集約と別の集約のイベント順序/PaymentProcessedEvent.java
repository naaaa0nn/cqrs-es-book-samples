package org.example.cqrsesbooksamples.chapter10._01;

// ▶ 決済集約で注文の支払いが処理された事実。対象の注文 ID を持つ
public record PaymentProcessedEvent(String orderId) {}
