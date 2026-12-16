package org.example.cqrsesbooksamples.chapter08._18;

import java.math.BigDecimal;

// ▶ 決済事業者へ送る注文参照と請求金額を持つ
public class PaymentRequest {
    private final String orderReference;
    private final BigDecimal amount;

    public PaymentRequest(String orderReference, BigDecimal amount) {
        this.orderReference = orderReference;
        this.amount = amount;
    }

    public String getOrderReference() {
        return orderReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
