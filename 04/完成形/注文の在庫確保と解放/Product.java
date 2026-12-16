// 紙面照合: 4.19
package org.example.cqrsesbooksamples.chapter04._20;

import java.math.BigDecimal;


// ▶ 商品の登録条件を判断する集約。状態には商品 ID を持つ
public record Product(String id) {
    // ▶ 商品名と価格の検査を通ったときだけ、登録の事実を返す
    public static ProductCreatedEvent create(String id, String name, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        return new ProductCreatedEvent(id, name, price);
    }

    // ▶ 商品名や価格はイベントに残し、復元した集約には商品 ID を持たせる
    public static Product applyEvent(ProductCreatedEvent event) {
        return new Product(event.productId());
    }

    public Product applyEvent(ProductEvent event) {
        return switch (event) {
            case ProductCreatedEvent e -> applyEvent(e);
            default -> throw new IllegalStateException("Unknown event type: " + event);
        };
    }
}
