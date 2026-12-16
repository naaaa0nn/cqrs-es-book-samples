package org.example.cqrsesbooksamples.chapter07.support;

// ▶ 指定した支払いプロセスを完了に進める依頼
public record CompletePaymentProcessCommand(PaymentProcessId paymentProcessId) {
}
