package org.example.cqrsesbooksamples.chapter04._20;

// ▶ 注文前の判断に使う投影上の数量。注文向けの確保は別途依頼する
public record InventoryQueryResult(int quantity) {}
