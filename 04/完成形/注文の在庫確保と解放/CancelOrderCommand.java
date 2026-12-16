package org.example.cqrsesbooksamples.chapter04._29;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 在庫を揃えられなかった注文の取消を依頼する
public record CancelOrderCommand(
    // ▶ @TargetAggregateIdentifier：Axon が取消先の注文集約を探す ID に orderId を使う
    @TargetAggregateIdentifier String orderId
) {}
