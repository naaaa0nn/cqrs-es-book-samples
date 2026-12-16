package org.example.cqrsesbooksamples.chapter07._19;

// ▶ 決済側の HTTP 受付が、発行した支払い ID と受付状態を返す形式
public record PaymentResponse(String paymentId, String status) {}
