package org.example.cqrsesbooksamples.chapter04._20;

// ▶ 商品の在庫が最初に作られたときの数量を残す
public record InventoryCreatedEvent(
    String productId,
    int quantity
) implements InventoryEvent {}
