// 紙面照合: 7.1
package org.example.cqrsesbooksamples.chapter07._01;

import java.math.BigDecimal;

import org.example.cqrsesbooksamples.chapter07.support.AccountId;
import org.example.cqrsesbooksamples.chapter07.support.PaymentMethod;
import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;


// ▶ 口座・金額・決済方式を受け付けた事実。後続の手配に必要な情報を持つ
public record PaymentProcessAcceptedEvent(
    PaymentProcessId paymentProcessId,  // プロセスを追跡するためのID
    AccountId accountId,
    BigDecimal amount,
    PaymentMethod paymentMethod
) implements PaymentProcessEvent {}
