package org.example.cqrsesbooksamples.chapter07._20;

import java.math.BigDecimal;

// ▶ 注文側から決済側へ Kafka で渡す支払い依頼。注文 ID と金額を持つ
public record PaymentRequestMessage(String orderId, BigDecimal amount) {}
