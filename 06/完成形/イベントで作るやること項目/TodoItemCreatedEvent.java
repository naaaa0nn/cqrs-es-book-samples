package org.example.cqrsesbooksamples.chapter06._30;

// 書籍6.26と同じ定義（修正版パッケージ用の再掲。正は _26 側）
// ▶ 項目集約が生まれた事実に、所属リストと項目の文面を残す
public record TodoItemCreatedEvent(String itemId, String todoListId, String text) {}
