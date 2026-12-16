package org.example.cqrsesbooksamples.chapter07.support;

// ▶ カード決済が拒否され、該当する支払いを続けられないことを伝える
public record CreditRejectedEvent(PaymentProcessId paymentProcessId) {
}
