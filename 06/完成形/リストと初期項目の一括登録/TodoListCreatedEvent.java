package org.example.cqrsesbooksamples.chapter06._34;

// 書籍6.26と同じ定義（createNew版パッケージ用の再掲。正は _26 側）
// ▶ リストの登録時に決まった ID と対象日を履歴に残す
public record TodoListCreatedEvent(String todoListId, java.time.LocalDate date) {}
