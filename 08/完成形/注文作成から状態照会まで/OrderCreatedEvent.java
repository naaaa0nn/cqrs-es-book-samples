package org.example.cqrsesbooksamples.chapter08._21;

// ▶ 注文が作られた事実。支払い依頼と状態の投影に ID と金額を渡す
public record OrderCreatedEvent(String orderId, int amount) {
    public String getOrderId() {
        return orderId;
    }

    public int getAmount() {
        return amount;
    }
}
