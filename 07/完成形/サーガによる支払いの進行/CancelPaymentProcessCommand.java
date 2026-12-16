package org.example.cqrsesbooksamples.chapter07.support;

// ▶ 支払いプロセスの取消を、対象 ID と拒否理由を添えて依頼する
public record CancelPaymentProcessCommand(PaymentProcessId paymentProcessId, String reason) {
}
