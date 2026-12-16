// 紙面照合: 6.10
package org.example.cqrsesbooksamples.chapter06._01;


// ▶ カード決済が業務上拒否された支払いを、支払い処理 ID で伝える
public record CreditRejectedEvent(PaymentProcessId paymentProcessId) {}
