package org.example.cqrsesbooksamples.chapter06._30;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// 書籍6.26と同じ定義（修正版パッケージ用の再掲。正は _26 側）
// ▶ 新しい項目の文面を渡し、既存のリストへの追加を依頼する
// ▶ @TargetAggregateIdentifier：Axon が追加先のリスト集約を探す ID に todoListId を使う
public record AddTodoItemCommand(@TargetAggregateIdentifier String todoListId, String text) {}
