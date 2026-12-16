package org.example.cqrsesbooksamples.chapter04._20;

import java.math.BigDecimal;

// ▶ 登録した商品名と価格を残し、照会用の商品情報の起点になる
public record ProductCreatedEvent(
    String productId,
    String name,
    BigDecimal price
) implements ProductEvent {}
