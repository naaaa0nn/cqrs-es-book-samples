package org.example.cqrsesbooksamples.chapter06._30;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// 書籍6.26と同じ定義（修正版パッケージ用の再掲。正は _26 側）
// ▶ 追加済み項目の ID と文面を渡し、項目集約として作成を依頼する
// ▶ @TargetAggregateIdentifier：Axon が作成・復元の対象を特定する項目集約の ID に itemId を使う
public record CreateTodoItemCommand(@TargetAggregateIdentifier String itemId, String todoListId, String text) {}
