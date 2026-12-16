package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 支払い期限を過ぎた注文を取り消すよう依頼する
public record CancelOrderCommand(String orderId) {}
