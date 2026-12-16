package org.example.cqrsesbooksamples.chapter08._21;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 注文状態の照会で使う、注文 ID ごとの読み取り用の行
// ▶ @Entity：JPA が注文状態の行を永続化する
@Entity
// ▶ @Table：JPA が注文状態を対応付ける表を order_status_08 に指定する
@Table(name = "order_status_08")
public class OrderStatusEntry {
    // ▶ @Id：JPA が orderId を注文状態の主キーとして使う
    @Id
    private String orderId;

    // ▶ @Enumerated：注文状態を CREATED などの名前で保存する
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    // ▶ JPA が注文状態を読み戻すとき、まず空の行オブジェクトを作るために使う
    protected OrderStatusEntry() {}

    public OrderStatusEntry(String orderId, OrderStatus status) {
        this.orderId = orderId;
        this.status = status;
    }

    public String getOrderId() { return orderId; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
}
