package org.example.cqrsesbooksamples.chapter08._15;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 注文一覧などに使える、金額・支払済みか・出荷状態の読み取り用の行
// ▶ @Entity：JPA が注文概要の行を永続化する
@Entity
// ▶ @Table：JPA が注文概要を対応付ける表を order_summary_08 に指定する
@Table(name = "order_summary_08")
public class OrderSummary {
    // ▶ @Id：JPA が orderId を注文概要の主キーとして使う
    @Id
    private String orderId;

    // ▶ @Enumerated：出荷の状態を CREATED や SHIPPED の名前で保存する
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private int amount;
    private boolean paymentCompleted;

    // ▶ JPA が注文概要を読み戻すとき、まず空の行オブジェクトを作るために使う
    protected OrderSummary() {}

    public OrderSummary(String orderId) {
        this.orderId = orderId;
        this.status = OrderStatus.CREATED;
    }

    public String getOrderId() { return orderId; }
    public OrderStatus getStatus() { return status; }
    public int getAmount() { return amount; }
    public boolean isPaymentCompleted() { return paymentCompleted; }

    public void setStatus(OrderStatus status) { this.status = status; }
    public void setAmount(int amount) { this.amount = amount; }
    public void setPaymentCompleted(boolean paymentCompleted) { this.paymentCompleted = paymentCompleted; }
}
