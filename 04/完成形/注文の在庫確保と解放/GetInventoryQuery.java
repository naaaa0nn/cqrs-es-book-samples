package org.example.cqrsesbooksamples.chapter04._20;

// ▶ 注文前の数量確認に使う。商品 ID を指定して在庫数を照会する
public record GetInventoryQuery(String productId) {}
