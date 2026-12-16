package org.example.cqrsesbooksamples.chapter08._01;

// ▶ 商品の在庫に指定数が加わった事実。最初の在庫と商品 ID を復元できる
public record InventoryAddedEvent(String productId, int quantity) {}
