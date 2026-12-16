package org.example.cqrsesbooksamples.chapter04._20;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 取消に向けて、ある注文に確保した商品の在庫を解放する依頼
public record ReleaseInventoryCommand(
    String productId,
    String orderId
) {
    // ▶ @TargetAggregateIdentifier：Axon が解放先を探す ID に、商品から作る InventoryId を使う
    @TargetAggregateIdentifier
    public InventoryId inventoryId() {
        return new InventoryId(productId);
    }
}
