package org.example.cqrsesbooksamples.chapter08._01;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// ▶ 商品ごとに在庫の増減を判断し、記録された増減から残数を復元する
// ▶ @Aggregate：Axon が商品の在庫集約を登録し、履歴を用いて復元する
@Aggregate
public class ProductInventoryAggregate {
    // ▶ @AggregateIdentifier：Axon が集約の ID として productId を使い、在庫履歴を特定する
    @AggregateIdentifier
    private String productId;
    private int quantity;

    // ▶ Axon が商品在庫を履歴から戻すとき、まず空の集約を作るために使う
    public ProductInventoryAggregate() {
    }

    // ▶ @CommandHandler：AddInventoryCommand が届くと Axon がこのコンストラクタで在庫集約を作る
    @CommandHandler
    public ProductInventoryAggregate(AddInventoryCommand command) {
        // ▶ 初回の在庫には正の数量が必要。ゼロ以下では作成を拒む
        if (command.quantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        // ▶ 初期在庫はコンストラクタを抜けた直後に反映され、保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(new InventoryAddedEvent(command.productId(), command.quantity()));
    }

    // ▶ @CommandHandler：Axon が RemoveInventoryCommand を受け、復元した商品在庫でこの処理を呼ぶ
    @CommandHandler
    public void handle(RemoveInventoryCommand command) {
        // ▶ 在庫を増やす負数や、残数を割り込む払出しを拒む
        if (command.quantity() < 0) {
            throw new IllegalArgumentException("Removal quantity must not be negative");
        }
        if (command.quantity() > quantity) {
            throw new IllegalStateException("Insufficient inventory");
        }
        // ▶ 払出しをその場で残数に反映し、保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(new InventoryRemovedEvent(command.productId(), command.quantity()));
    }

    // ▶ @EventSourcingHandler：在庫追加の新規適用時と履歴からの復元時に Axon が呼び、残数を増やす
    @EventSourcingHandler
    public void on(InventoryAddedEvent event) {
        this.productId = event.productId();
        this.quantity += event.quantity();
    }

    // ▶ @EventSourcingHandler：払出しの新規適用時と履歴からの復元時に Axon が呼び、残数を減らす
    @EventSourcingHandler
    public void on(InventoryRemovedEvent event) {
        this.quantity -= event.quantity();
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
}
