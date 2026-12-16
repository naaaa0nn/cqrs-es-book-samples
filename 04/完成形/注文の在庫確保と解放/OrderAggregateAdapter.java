// 検証補助: 4.25
package org.example.cqrsesbooksamples.chapter04._29;

import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 注文の判断を Order に任せ、Axon が扱うイベントに載せる
// ▶ @Aggregate：Axon が注文コマンドの受け手と履歴の復元先として登録する
@Aggregate
public class OrderAggregateAdapter {
    // ▶ @AggregateIdentifier：Axon がこの注文集約を識別する ID に Order の ID を使う
    @AggregateIdentifier
    private String orderId() {
        return order == null ? null : order.id();
    }
    private Order order;

    // ▶ Axon が履歴から注文を復元するとき、初めに空の集約を作るために使う
    public OrderAggregateAdapter() {
    }

    // ▶ @CommandHandler：Axon が CreateOrderCommand を受け、このコンストラクタで注文を作る
    @CommandHandler
    public OrderAggregateAdapter(CreateOrderCommand command) {
        var orderId = UUID.randomUUID().toString();
        var event = Order.create(orderId, command.orderLines());
        // ▶ コンストラクタを抜けた直後に Axon が on を呼ぶ。履歴はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(event);
    }

    // ▶ @CommandHandler：Axon が CompleteOrderCommand を受け、復元した注文でこのメソッドを呼ぶ
    @CommandHandler
    public void handle(CompleteOrderCommand command) {
        AggregateLifecycle.apply(order.complete());
    }

    // ▶ @CommandHandler：Axon が CancelOrderCommand を受け、復元した注文でこのメソッドを呼ぶ
    @CommandHandler
    public void handle(CancelOrderCommand command) {
        AggregateLifecycle.apply(order.cancel());
    }

    // ▶ @EventSourcingHandler：Axon が OrderEvent の新規適用時と履歴からの復元時に呼び、注文に反映する
    @EventSourcingHandler
    public void on(OrderEvent event) {
        if (order != null) {
            order = order.applyEvent(event);
        } else {
            if (event instanceof OrderCreatedEvent e) {
                order = Order.applyEvent(e);
            } else {
                throw new IllegalStateException("Expected OrderCreatedEvent");
            }
        }
    }
}
