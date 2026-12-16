// 紙面照合: 4.25
package org.example.cqrsesbooksamples.chapter04._29;

import java.util.List;
import java.util.LinkedHashMap;


// ▶ 明細と進行状態を持ち、確定・取消が許されるか判断する注文集約
public record Order(String id, OrderStatus status, List<OrderLine> orderLines) {
    public static OrderCreatedEvent create(String id, List<OrderLine> orderLines) {
        if (orderLines == null || orderLines.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one line");
        }
        // ▶ 同じ商品を初出順にまとめ、商品ごとの確保依頼を一つにする
        var quantities = new LinkedHashMap<String, Integer>();
        for (var line : orderLines) {
            quantities.merge(line.productId(), line.quantity(), Math::addExact);
        }
        var combinedLines = quantities.entrySet().stream()
            .map(entry -> new OrderLine(entry.getKey(), entry.getValue()))
            .toList();
        return new OrderCreatedEvent(id, combinedLines);
    }

    // ▶ 全明細分の確保を終えたという依頼を、保留中の注文にだけ認める
    public OrderCompletedEvent complete() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be completed");
        }
        return new OrderCompletedEvent(id);
    }

    // ▶ 在庫を揃えられなかったという依頼を、保留中の注文にだけ認める
    public OrderCancelledEvent cancel() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be cancelled");
        }
        return new OrderCancelledEvent(id);
    }

    public static Order applyEvent(OrderCreatedEvent event) {
        return new Order(
            event.orderId(),
            OrderStatus.PENDING,
            List.copyOf(event.orderLines())
        );
    }

    // ▶ 過去の事実から状態を作るときは、確定や取消の可否を判定し直さない
    public Order applyEvent(OrderEvent event) {
        return switch (event) {
            case OrderCreatedEvent e -> applyEvent(e);
            case OrderCompletedEvent _ -> new Order(id, OrderStatus.COMPLETED, orderLines);
            case OrderCancelledEvent _ -> new Order(id, OrderStatus.CANCELLED, orderLines);
        };
    }
}
