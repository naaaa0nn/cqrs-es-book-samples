package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 完了通知を扱った事実を、支払い ID と対象口座に結び付ける
public record PaymentCompletionNotifiedEvent(
    PaymentProcessId paymentProcessId,
    AccountId accountId
) {
}
