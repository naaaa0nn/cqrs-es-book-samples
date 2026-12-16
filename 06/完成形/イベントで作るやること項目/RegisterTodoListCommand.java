package org.example.cqrsesbooksamples.chapter06._30;

import java.time.LocalDate;
import java.util.List;

// 書籍6.26と同じ定義（修正版パッケージ用の再掲。正は _26 側）
// ▶ リストの対象日と初期項目の文面を、リスト登録の処理に渡す
public record RegisterTodoListCommand(LocalDate date, List<String> itemTexts) {}
