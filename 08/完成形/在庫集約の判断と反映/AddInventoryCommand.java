package org.example.cqrsesbooksamples.chapter08._01;

// ▶ 商品の在庫集約を、指定した正の在庫数で新しく作る依頼
public record AddInventoryCommand(String productId, int quantity) {}
