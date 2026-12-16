package org.example.cqrsesbooksamples.chapter07._20;

import java.math.BigDecimal;

// ▶ 注文側で支払い依頼を作るための注文 ID と請求金額を持つ
public class Order {
    private final String id;
    private final BigDecimal amount;

    public Order(String id, BigDecimal amount) {
        this.id = id;
        this.amount = amount;
    }

    public String getId() { return id; }
    public BigDecimal getAmount() { return amount; }
}
