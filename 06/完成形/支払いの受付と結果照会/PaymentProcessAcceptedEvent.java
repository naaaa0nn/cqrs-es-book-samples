// 紙面照合: 6.4
package org.example.cqrsesbooksamples.chapter06._01;

import java.math.BigDecimal;


// ▶ 支払いの受付を記録する。手段と金額は後続の決済や振込の依頼に使う
public record PaymentProcessAcceptedEvent(
    PaymentProcessId paymentProcessId,
    AccountId accountId,
    BigDecimal amount,
    PaymentMethod paymentMethod
) implements PaymentProcessEvent {}
