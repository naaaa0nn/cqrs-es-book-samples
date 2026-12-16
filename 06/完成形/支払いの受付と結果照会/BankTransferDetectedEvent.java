package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 着金を検知した支払いを示し、振込依頼の受付とは別に完了判断の起点となる
public record BankTransferDetectedEvent(
    PaymentProcessId paymentProcessId
) {}
