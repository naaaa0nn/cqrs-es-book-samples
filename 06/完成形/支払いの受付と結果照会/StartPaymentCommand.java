// 紙面照合: 6.2
package org.example.cqrsesbooksamples.chapter06._01;

import java.math.BigDecimal;
import java.util.UUID;


// processId は呼び出し元が採番して渡せる（省略時は集約が採番）
// ▶ 口座・金額・手段を渡し、支払いを受け付ける集約の作成を依頼する
public record StartPaymentCommand(UUID processId, UUID accountId, BigDecimal amount, PaymentMethod paymentMethod) {
    public StartPaymentCommand(UUID accountId, BigDecimal amount, PaymentMethod paymentMethod) {
        this(null, accountId, amount, paymentMethod);
    }
}
