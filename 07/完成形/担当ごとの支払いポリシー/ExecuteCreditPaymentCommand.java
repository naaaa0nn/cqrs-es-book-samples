package org.example.cqrsesbooksamples.chapter07.support;

import java.math.BigDecimal;

// ▶ 指定の支払いについて、口座と金額を添えてカード決済を依頼する
public record ExecuteCreditPaymentCommand(PaymentProcessId paymentProcessId, AccountId accountId, BigDecimal amount) {
}
