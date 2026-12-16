package org.example.cqrsesbooksamples.chapter04._20;

// ▶ どの注文の商品を確保できなかったかを、サーガに知らせる
public record InventoryReservationFailedEvent(
    String productId,
    String orderId
) implements InventoryEvent {}
