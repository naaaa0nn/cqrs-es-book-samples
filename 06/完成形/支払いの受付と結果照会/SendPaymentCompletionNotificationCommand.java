package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 完了した支払いを ID で指定し、その支払いの通知を依頼する
public record SendPaymentCompletionNotificationCommand(PaymentProcessId paymentProcessId) {
}
