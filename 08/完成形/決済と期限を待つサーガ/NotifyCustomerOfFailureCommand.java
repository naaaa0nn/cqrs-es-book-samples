package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 指定した注文の決済失敗を顧客へ知らせる依頼
public record NotifyCustomerOfFailureCommand(String orderId) {}
