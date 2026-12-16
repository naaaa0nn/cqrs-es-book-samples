package org.example.cqrsesbooksamples.chapter06._30;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 今後の項目追加を止めるため、指定のリストを締めるよう依頼する
// ▶ @TargetAggregateIdentifier：Axon が締めるリスト集約を探す ID に todoListId を使う
public record CloseTodoListCommand(@TargetAggregateIdentifier String todoListId) {}
