package org.example.cqrsesbooksamples.chapter07.support;

import java.math.BigDecimal;
import java.util.UUID;

// processId は追跡用に呼び出し側で採番して渡す（省略時は集約側で採番）
// ▶ 口座・金額・決済方式を渡し、新しい支払いの受付を依頼する
public record StartPaymentCommand(UUID processId, UUID accountId, BigDecimal amount, PaymentMethod paymentMethod) {
    public StartPaymentCommand(UUID accountId, BigDecimal amount, PaymentMethod paymentMethod) {
        this(null, accountId, amount, paymentMethod);
    }
}
