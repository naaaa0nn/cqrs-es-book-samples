package org.example.cqrsesbooksamples.chapter04._20;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

// ▶ 商品情報つきの照会と注文前の数量照会に、同じ投影から答える
// ▶ @Component：Spring が照会ハンドラを管理し、Axon による検出の対象になる
@Component
public class ProductInventoryQueryHandler {
    private final ProductInventoryViewRepository repository;

    public ProductInventoryQueryHandler(ProductInventoryViewRepository repository) {
        this.repository = repository;
    }

    // ▶ @QueryHandler：Axon が GetProductInventoryQuery を受けると呼び、名称・価格・数量を返す
    @QueryHandler
    public ProductInventoryQueryResult handle(GetProductInventoryQuery query) {
        var view = repository.findById(query.productId()).orElseThrow();
        return new ProductInventoryQueryResult(view.getName(), view.getPrice(), view.getQuantity());
    }

    // ▶ @QueryHandler：Axon が GetInventoryQuery を受けると呼び、注文前に確認する数量を返す
    @QueryHandler
    public InventoryQueryResult handle(GetInventoryQuery query) {
        var view = repository.findById(query.productId()).orElseThrow();
        return new InventoryQueryResult(view.getQuantity());
    }
}
