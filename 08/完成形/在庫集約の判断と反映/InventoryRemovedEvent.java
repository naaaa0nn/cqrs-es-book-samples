package org.example.cqrsesbooksamples.chapter08._01;

// ▶ 指定した商品の在庫から数量を減らした事実
public record InventoryRemovedEvent(String productId, int quantity) {}
