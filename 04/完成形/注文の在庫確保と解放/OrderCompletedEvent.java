package org.example.cqrsesbooksamples.chapter04._29;

// ▶ 全明細の在庫が揃った注文を確定したことを残す
public record OrderCompletedEvent(String orderId) implements OrderEvent {}
