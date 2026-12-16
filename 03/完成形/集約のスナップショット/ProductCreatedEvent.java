package org.example.cqrsesbooksamples.chapter03._01;

import java.math.BigDecimal;

// ▶ 商品が登録された事実。復元時にはこの情報から在庫の初期状態を作る
public record ProductCreatedEvent(
    String productId,
    String name,
    BigDecimal price,
    int initialStock
) {}
