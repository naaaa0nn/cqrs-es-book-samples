package org.example.cqrsesbooksamples.chapter04._29;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 全明細の在庫を確保した注文の確定を依頼する
public record CompleteOrderCommand(
    // ▶ @TargetAggregateIdentifier：Axon が確定先の注文集約を探す ID に orderId を使う
    @TargetAggregateIdentifier String orderId
) {}
