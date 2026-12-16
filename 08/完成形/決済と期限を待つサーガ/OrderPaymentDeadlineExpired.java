package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 決済期限の到来を知らせるイベント。対象の注文を再確認する目印
public record OrderPaymentDeadlineExpired(String orderId) {}
