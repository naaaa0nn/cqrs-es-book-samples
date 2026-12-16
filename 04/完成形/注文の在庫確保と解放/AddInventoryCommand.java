package org.example.cqrsesbooksamples.chapter04._20;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 商品の入庫数を在庫集約に届ける。対象の在庫がなければ初回入庫になる
public record AddInventoryCommand(
    String productId,
    int quantity
) {
    // ▶ @TargetAggregateIdentifier：Axon が入庫先を探す ID に、商品から作る InventoryId を使う
    @TargetAggregateIdentifier
    public InventoryId inventoryId() {
        return new InventoryId(productId);
    }
}
