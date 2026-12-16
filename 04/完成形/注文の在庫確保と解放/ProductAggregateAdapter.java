// 紙面照合: 4.19
package org.example.cqrsesbooksamples.chapter04._20;

import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 商品の新規登録を Product に判断させ、作成の事実を履歴につなぐ
// ▶ @Aggregate：Axon が商品登録の受け手と履歴の復元先として登録する
@Aggregate
public class ProductAggregateAdapter {
    // ▶ @AggregateIdentifier：Axon がこの商品集約を識別する ID に Product の ID を使う
    @AggregateIdentifier
    private String productId() {
        return product == null ? null : product.id();
    }
    private Product product;

    // ▶ Axon が履歴から商品を復元するとき、初めに空の集約を作るために使う
    public ProductAggregateAdapter() {
    }

    // ▶ @CommandHandler：Axon が CreateProductCommand を受け、このコンストラクタで商品を作る
    @CommandHandler
    public ProductAggregateAdapter(CreateProductCommand command) {
        var productId = UUID.randomUUID().toString();
        var event = Product.create(productId, command.name(), command.price());
        // ▶ 商品の作成をコンストラクタ終了直後に on で反映し、コマンド処理のコミットで確定する
        AggregateLifecycle.apply(event);
    }

    // ▶ @EventSourcingHandler：Axon が ProductEvent の新規適用時と履歴からの復元時に呼び、商品に反映する
    @EventSourcingHandler
    public void on(ProductEvent event) {
        if (product != null) {
            product = product.applyEvent(event);
        } else {
            if (event instanceof ProductCreatedEvent e) {
                product = Product.applyEvent(e);
            } else {
                throw new IllegalStateException("Expected ProductCreatedEvent");
            }
        }
    }
}
