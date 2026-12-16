package org.example.cqrsesbooksamples.chapter06._34;

// 書籍6.26と同じ定義（createNew版パッケージ用の再掲。正は _26 側）
// ▶ 作られた項目の ID・所属リスト・文面を、項目側の履歴に残す
public record TodoItemCreatedEvent(String itemId, String todoListId, String text) {}
