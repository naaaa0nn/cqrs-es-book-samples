package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 決済の呼び出しに失敗した理由と、再試行に使える元の依頼を残す
public record CreditMakePaymentFailedEvent(ExecuteCreditPaymentCommand command, String message) {}
