package org.example.cqrsesbooksamples.chapter02._17;

// ▶ 注文履歴の先頭に置く、注文 ID と金額を持つ事実
record OrderPlacedEvent(String orderId, int amount) {
}

// ▶ 注文に品目が加わった事実。注文と品目の ID を履歴に残す
record OrderItemAddedEvent(String orderId, String itemId) {
}

// ▶ 注文が確定した位置を履歴の中で見分ける事実
record OrderConfirmedEvent(String orderId) {
}

// ▶ 注文が出荷されたことを履歴の末尾に残す事実
record OrderShippedEvent(String orderId) {
}
