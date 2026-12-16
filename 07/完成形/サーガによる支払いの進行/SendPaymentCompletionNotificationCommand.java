package org.example.cqrsesbooksamples.chapter07.support;

// ▶ 指定した支払いが完了したことを知らせるよう依頼する
public record SendPaymentCompletionNotificationCommand(PaymentProcessId paymentProcessId) {
}
