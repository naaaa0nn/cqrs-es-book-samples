// 紙面照合: 4.20, 4.26
package org.example.cqrsesbooksamples.chapter04._20;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 入庫・確保・解放の依頼を Inventory に渡し、その判断を履歴につなぐ
// ▶ @Aggregate：Axon が在庫のコマンドと履歴を扱う集約として登録する
@Aggregate
public class InventoryAggregateAdapter {
    // ▶ @AggregateIdentifier：Axon がこの在庫集約を識別する ID に InventoryId を使う
    @AggregateIdentifier
    private InventoryId inventoryId() {
        return inventory == null ? null : new InventoryId(inventory.productId());
    }
    private Inventory inventory;

    // ▶ Axon が新規作成時や履歴から在庫を復元するとき、初めに空の集約を作るために使う
    public InventoryAggregateAdapter() {
    }


    // ▶ @CommandHandler：Axon が AddInventoryCommand を受け、このメソッドを呼ぶ
    @CommandHandler
    // ▶ @CreationPolicy：Axon は対象の在庫集約がなければ作り、あれば復元して入庫の依頼を渡す
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(AddInventoryCommand command) {
        var event = inventory == null
            ? Inventory.create(command.productId(), command.quantity())
            : inventory.add(command.quantity());
        // ▶ ここで在庫状態に反映し、コマンド処理のコミットで履歴が確定する
        AggregateLifecycle.apply(event);
    }


    // ▶ @CommandHandler：Axon が ReserveInventoryCommand を受け、復元した在庫でこのメソッドを呼ぶ
    @CommandHandler
    public void handle(ReserveInventoryCommand command) {
        AggregateLifecycle.apply(
            inventory.reserve(command.quantity(), command.orderId()));
    }

    // ▶ @CommandHandler：Axon が ReleaseInventoryCommand を受け、復元した在庫でこのメソッドを呼ぶ
    @CommandHandler
    public void handle(ReleaseInventoryCommand command) {
        inventory.release(command.orderId())
            .ifPresent(AggregateLifecycle::apply);
    }

    // ▶ @EventSourcingHandler：Axon が InventoryEvent の新規適用時と履歴からの復元時に呼び、在庫を更新する
    @EventSourcingHandler
    public void on(InventoryEvent event) {
        if (inventory != null) {
            inventory = inventory.applyEvent(event);
        } else {
            if (event instanceof InventoryCreatedEvent e) {
                inventory = Inventory.applyEvent(e);
            } else {
                throw new IllegalStateException("Expected InventoryCreatedEvent");
            }
        }
    }
}
