// 紙面照合: 6.6
package org.example.cqrsesbooksamples.chapter06._01;

import java.math.BigDecimal;


// ▶ カード決済の対象・額と、再送に引き継ぐ試行のカウントを運ぶ
public record ExecuteCreditPaymentCommand(PaymentProcessId paymentProcessId, AccountId accountId, BigDecimal amount, int count) {
    public ExecuteCreditPaymentCommand(PaymentProcessId paymentProcessId, AccountId accountId, BigDecimal amount) {
        this(paymentProcessId, accountId, amount, 0);
    }
    // ▶ 再送用にカウントを進めた別の依頼を作り、元の依頼は残す
    public ExecuteCreditPaymentCommand countUp() {
        return new ExecuteCreditPaymentCommand(paymentProcessId, accountId, amount, count + 1);
    }
}
