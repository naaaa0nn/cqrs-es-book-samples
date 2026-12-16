// 紙面照合: 3.1
package org.example.cqrsesbooksamples.chapter03._01;

import java.math.BigDecimal;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// 削除済み（旧 3.1）
// ▶ 商品の情報と在庫を履歴から復元し、現在の在庫に応じた状態を持つ集約
// ▶ @Aggregate：Axon の集約として登録し、productSnapshotTrigger をスナップショットの条件に使う
@Aggregate(snapshotTriggerDefinition = "productSnapshotTrigger")
public class ProductAggregate {
    // ▶ @AggregateIdentifier：productId を Axon の集約 ID に指定し、商品のイベント履歴を特定する
    @AggregateIdentifier
    private String productId;
    private String name;
    private BigDecimal price;
    private int stockQuantity;
    private ProductStatus status;

    // ▶ Axon が履歴を適用し始めるための空の商品集約を用意する
    public ProductAggregate() {
    }

    // ▶ @CommandHandler：Axon が CreateProductCommand を受け、このコンストラクタで商品集約を作る
    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        // ▶ コンストラクタを抜けた直後に商品を初期化し、コマンド処理のコミットで履歴を確定する
        AggregateLifecycle.apply(new ProductCreatedEvent(
            command.productId(), command.name(), command.price(), command.initialStock()));
    }

    // ▶ @CommandHandler：Axon が UpdateStockCommand の宛先を ID で復元し、このメソッドを呼ぶ
    @CommandHandler
    public void handle(UpdateStockCommand command) {
        // ▶ 在庫の増減はこの場で on が反映する。履歴への保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(new StockUpdatedEvent(command.productId(), command.quantity()));
    }

    // イベントソーシングハンドラは通常通り実装
    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が呼び、ProductCreatedEvent で商品情報を設定する
    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.productId();
        this.name = event.name();
        this.price = event.price();
        this.stockQuantity = event.initialStock();
        this.status = ProductStatus.AVAILABLE;
    }

    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が呼び、StockUpdatedEvent の増減を在庫に反映する
    @EventSourcingHandler
    public void on(StockUpdatedEvent event) {
        this.stockQuantity += event.quantity();
        // ▶ 在庫の増減を反映した結果として、販売可能か在庫切れかを決める
        if (this.stockQuantity <= 0) {
            this.status = ProductStatus.OUT_OF_STOCK;
        } else {
            this.status = ProductStatus.AVAILABLE;
        }
    }
}
