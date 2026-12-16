package org.example.cqrsesbooksamples.chapter08._21;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 支払い処理を経た注文を完了に進める依頼
// ▶ @TargetAggregateIdentifier：Axon が orderId を使い、完了させる注文集約を特定する
public record CompleteOrderCommand(@TargetAggregateIdentifier String orderId) {}
