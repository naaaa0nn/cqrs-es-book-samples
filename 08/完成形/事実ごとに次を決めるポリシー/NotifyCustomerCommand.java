package org.example.cqrsesbooksamples.chapter08._07;

// ▶ 在庫を確保できた注文について、顧客に知らせるよう依頼する
public record NotifyCustomerCommand(String orderId) {}
