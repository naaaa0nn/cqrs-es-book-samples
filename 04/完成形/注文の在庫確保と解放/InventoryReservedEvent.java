package org.example.cqrsesbooksamples.chapter04._20;

// ▶ どの注文にどの商品を何個確保したかを残し、サーガの次の判断に渡す
public record InventoryReservedEvent(
    String productId,
    int quantity,
    String orderId
) implements InventoryEvent {}
