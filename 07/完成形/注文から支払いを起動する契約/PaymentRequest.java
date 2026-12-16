package org.example.cqrsesbooksamples.chapter07._19;

import java.math.BigDecimal;

// ▶ 決済側の HTTP 受付が受け取る注文 ID・金額・決済方式
public record PaymentRequest(String orderId, BigDecimal amount, String paymentMethod) {}
