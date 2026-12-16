package org.example.cqrsesbooksamples.chapter07.support;

import java.math.BigDecimal;

// ▶ 指定の支払いについて、口座と金額を添えて振込の手配を依頼する
public record RequestBankTransferCommand(PaymentProcessId paymentProcessId, AccountId accountId, BigDecimal amount) {
}
