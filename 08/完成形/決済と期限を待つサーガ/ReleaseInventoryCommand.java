package org.example.cqrsesbooksamples.chapter08._11;

// ▶ 決済に失敗した注文のために確保した在庫を戻す依頼
public record ReleaseInventoryCommand(String orderId) {}
