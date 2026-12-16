package org.example.cqrsesbooksamples.chapter08._07;

// ▶ 注文用の在庫を確保した事実。顧客への通知を依頼するきっかけになる
public record InventoryReservedEvent(String orderId) {}
