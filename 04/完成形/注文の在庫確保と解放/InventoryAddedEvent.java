package org.example.cqrsesbooksamples.chapter04._20;

// ▶ 入庫で商品の総在庫が何個増えたかを残す
public record InventoryAddedEvent(
    String productId,
    int quantity
) implements InventoryEvent {}
