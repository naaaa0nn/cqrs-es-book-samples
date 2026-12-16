// 紙面照合: 7.1
package org.example.cqrsesbooksamples.chapter07._01;

import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;


// ▶ 支払いに関する複数の事実を、同じ支払いの出来事として扱うための契約
public interface PaymentProcessEvent {
    PaymentProcessId paymentProcessId();  // すべてのイベントで必須のID
}
