// 紙面照合: 6.1
package org.example.cqrsesbooksamples.chapter06._01;

import java.math.BigDecimal;
import java.util.UUID;


// ▶ 受付 ID を返す支払い API が受け取る口座・金額・支払い手段
public record PaymentsPostRequest(UUID accountId, BigDecimal amount, PaymentMethod paymentMethod) {}
