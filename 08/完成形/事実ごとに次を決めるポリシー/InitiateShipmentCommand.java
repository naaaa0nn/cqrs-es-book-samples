package org.example.cqrsesbooksamples.chapter08._07;

// ▶ 支払い済みの注文の出荷手配を始めるよう依頼する
public record InitiateShipmentCommand(String orderId) {}
