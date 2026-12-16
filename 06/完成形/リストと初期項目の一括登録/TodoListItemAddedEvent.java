package org.example.cqrsesbooksamples.chapter06._34;

// 書籍6.30と同じ定義（createNew版パッケージ用の再掲。正は _30 側）
// ▶ リスト側の履歴に、登録した初期項目との関連と文面を残す
public record TodoListItemAddedEvent(String todoListId, String itemId, String text) {}
