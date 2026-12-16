package org.example.cqrsesbooksamples.chapter08._15;

// ▶ 注文が出荷された事実。注文概要の出荷状態を更新する根拠になる
public record OrderShippedEvent(String orderId) {}
