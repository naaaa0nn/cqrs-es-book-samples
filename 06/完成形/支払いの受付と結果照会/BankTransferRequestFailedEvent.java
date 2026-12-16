package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 振込依頼の呼び出しが失敗した支払いと、その理由を伝える
public record BankTransferRequestFailedEvent(
    PaymentProcessId paymentProcessId,
    String reason
) {}
