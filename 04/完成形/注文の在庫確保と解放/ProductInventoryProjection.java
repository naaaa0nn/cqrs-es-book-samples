// 紙面照合: 4.22
package org.example.cqrsesbooksamples.chapter04._20;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 商品登録と入庫の事実から、照会用の商品名・価格・数量を表に揃える
// ▶ @Component：Spring が投影を管理し、リポジトリを注入できるようにする
@Component
// ▶ @ProcessingGroup：Axon が商品と入庫の購読を product-inventory にまとめ、処理位置を共有する
@ProcessingGroup("product-inventory")
public class ProductInventoryProjection {
    private final ProductInventoryViewRepository repository;

    public ProductInventoryProjection(ProductInventoryViewRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：Axon が ProductCreatedEvent を配信すると呼ばれ、数量ゼロの商品行を作る
    @EventHandler
    public void on(ProductCreatedEvent event) {
        var view = new ProductInventoryView(
            event.productId(),
            event.name(),
            event.price(),
            0
        );
        repository.save(view);
    }

    // ▶ @EventHandler：Axon が InventoryCreatedEvent を配信すると呼ばれ、商品行に初回数量を入れる
    @EventHandler
    public void on(InventoryCreatedEvent event) {
        var view = repository.findById(event.productId())
            .orElseThrow();
        view.setQuantity(event.quantity());
        repository.save(view);
    }

    // ▶ @EventHandler：Axon が InventoryAddedEvent を配信すると呼ばれ、商品行に入庫数を足す
    @EventHandler
    public void on(InventoryAddedEvent event) {
        var view = repository.findById(event.productId())
            .orElseThrow();
        view.setQuantity(view.getQuantity() + event.quantity());
        repository.save(view);
    }
}
