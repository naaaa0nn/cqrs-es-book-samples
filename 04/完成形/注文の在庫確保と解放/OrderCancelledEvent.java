package org.example.cqrsesbooksamples.chapter04._29;

// ▶ 在庫を揃えられなかった注文が、取消済みになったことを残す
public record OrderCancelledEvent(String orderId) implements OrderEvent {}
