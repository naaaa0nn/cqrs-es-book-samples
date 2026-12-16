package org.example.cqrsesbooksamples.chapter03._01;

// ▶ 商品の在庫をいくつ増減したかという事実。履歴から在庫数を復元する材料
public record StockUpdatedEvent(
    String productId,
    int quantity
) {}
