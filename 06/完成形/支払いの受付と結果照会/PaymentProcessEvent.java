// 紙面照合: 6.4
package org.example.cqrsesbooksamples.chapter06._01;


// ▶ 受付と完了の事実を、同じ支払いの履歴として扱うための契約
public interface PaymentProcessEvent {
    PaymentProcessId paymentProcessId();
}
