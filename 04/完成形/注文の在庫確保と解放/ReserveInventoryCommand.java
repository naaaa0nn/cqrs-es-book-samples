package org.example.cqrsesbooksamples.chapter04._20;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ ある注文のために、商品を指定数だけ確保する依頼
public record ReserveInventoryCommand(
    String productId,
    int quantity,
    String orderId
) {
    // ▶ @TargetAggregateIdentifier：Axon が確保先を探す ID に、商品から作る InventoryId を使う
    @TargetAggregateIdentifier
    public InventoryId inventoryId() {
        return new InventoryId(productId);
    }
}
