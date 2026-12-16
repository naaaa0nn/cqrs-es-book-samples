package org.example.cqrsesbooksamples.chapter07._01;

import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;

// ▶ 指定した支払いのカード決済が承認された事実
public record CreditAcceptedEvent(PaymentProcessId paymentProcessId) implements PaymentProcessEvent {}
