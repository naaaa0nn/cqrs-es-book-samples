package org.example.cqrsesbooksamples.chapter04._20;

// ▶ 注文向けに確保した何個を、商品の利用可能な在庫に戻したかを残す
public record InventoryReleasedEvent(
    String productId,
    int quantity,
    String orderId
) implements InventoryEvent {}
