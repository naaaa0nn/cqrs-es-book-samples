package org.example.cqrsesbooksamples.chapter08._21;

// ▶ 指定した注文 ID の進捗を、投影の状態から問い合わせる
public record GetOrderStatusQuery(String orderId) {}
