package org.example.cqrsesbooksamples.chapter08._07;

// ▶ 指定した注文の支払いが済んだ事実。出荷手配の起点になる
public record OrderPaidEvent(String orderId) {}
