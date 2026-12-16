package org.example.cqrsesbooksamples.chapter04._20;

import java.math.BigDecimal;

// ▶ 商品名と価格を渡し、新しい商品の登録を依頼する
public record CreateProductCommand(
    String name,
    BigDecimal price
) {}
