package org.example.cqrsesbooksamples.chapter04._20;

import java.math.BigDecimal;

// ▶ 在庫照会 API がクライアントに返す商品表示用のデータ
public record ProductInventoryResponse(
    String name,
    BigDecimal price,
    int quantity
) {}
