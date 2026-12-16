package org.example.cqrsesbooksamples.chapter04._20;

import java.math.BigDecimal;

// ▶ 商品別在庫の照会ハンドラから、名称・価格・数量を返すための値
public record ProductInventoryQueryResult(String name, BigDecimal price, int quantity) {}
