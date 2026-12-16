package org.example.cqrsesbooksamples.chapter03._01;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 商品 ID を指定し、在庫数の増減を商品集約に依頼する
public record UpdateStockCommand(
    // ▶ @TargetAggregateIdentifier：productId を在庫更新コマンドの宛先となる集約 ID に指定する
    @TargetAggregateIdentifier String productId,
    int quantity
) {}
