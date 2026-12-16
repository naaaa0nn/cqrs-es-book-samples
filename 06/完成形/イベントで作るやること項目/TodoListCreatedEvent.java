package org.example.cqrsesbooksamples.chapter06._30;

import java.time.LocalDate;

// 書籍6.26と同じ定義（修正版パッケージ用の再掲。正は _26 側）
// ▶ リストの登録時に決まった ID と対象日を履歴に残す
public record TodoListCreatedEvent(String todoListId, LocalDate date) {}
