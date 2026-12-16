package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 注文が出荷された事実。注文のサーガが終了するきっかけになる
public record OrderShippedEvent(String orderId) {}
