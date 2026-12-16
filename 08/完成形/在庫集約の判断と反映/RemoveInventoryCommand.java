package org.example.cqrsesbooksamples.chapter08._01;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 商品在庫から指定数量を払い出す依頼
// ▶ @TargetAggregateIdentifier：Axon が productId を使い、払出し先の在庫集約を特定する
public record RemoveInventoryCommand(@TargetAggregateIdentifier String productId, int quantity) {}
