package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 決済が済んだ注文の出荷を依頼する
public record ShipOrderCommand(String orderId) {}
