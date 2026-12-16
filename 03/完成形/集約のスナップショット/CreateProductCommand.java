package org.example.cqrsesbooksamples.chapter03._01;

import java.math.BigDecimal;

// ▶ ID・名前・価格・初期在庫を指定し、商品の新規登録を依頼する
public record CreateProductCommand(
    String productId,
    String name,
    BigDecimal price,
    int initialStock
) {}
