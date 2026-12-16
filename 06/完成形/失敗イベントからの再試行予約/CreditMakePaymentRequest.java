package org.example.cqrsesbooksamples.chapter06._01;

import java.math.BigDecimal;

// ▶ カード決済 API に、支払いと口座の ID、請求する金額を渡す
public record CreditMakePaymentRequest(
    PaymentProcessId paymentProcessId,
    AccountId accountId,
    BigDecimal amount
) {}
