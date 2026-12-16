package org.example.cqrsesbooksamples.chapter07.support;

// ▶ 支払い完了の通知を送った事実。サーガが終了する目印になる
public record NotificationPaymentExecutionSentEvent(PaymentProcessId paymentProcessId) {
}
