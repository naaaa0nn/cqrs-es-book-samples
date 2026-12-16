package org.example.cqrsesbooksamples.chapter08._21;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// ▶ 注文の作成・支払い処理・完了を受け持ち、各段階の事実を記録する
// ▶ @Aggregate：Axon が注文集約をコマンドの受け手として登録する
@Aggregate
public class OrderAggregate {
    // ▶ @AggregateIdentifier：Axon が集約の ID として orderId を使い、注文の履歴を特定する
    @AggregateIdentifier
    private String orderId;

    // ▶ Axon が注文を履歴から戻すとき、まず空の集約を作るために使う
    public OrderAggregate() {
    }

    // ▶ @CommandHandler：CreateOrderCommand が届くと Axon がこのコンストラクタで注文集約を作る
    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        // 金額の業務検証は読み取り側のハンドラが担う（DLQ退避経路の題材のため）
        // ▶ 注文作成はコンストラクタを抜けた直後に状態へ反映され、保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(new OrderCreatedEvent(command.orderId(), command.amount()));
    }

    // ▶ @CommandHandler：Axon が ProcessPaymentCommand を受け、復元した注文でこの処理を呼ぶ
    @CommandHandler
    public void handle(ProcessPaymentCommand command) {
        AggregateLifecycle.apply(new PaymentProcessedEvent(command.orderId()));
    }

    // ▶ @CommandHandler：Axon が CompleteOrderCommand を受け、復元した注文でこの処理を呼ぶ
    @CommandHandler
    public void handle(CompleteOrderCommand command) {
        AggregateLifecycle.apply(new OrderCompletedEvent(command.orderId()));
    }

    // ▶ @EventSourcingHandler：注文作成の新規適用時と履歴からの復元時に Axon が呼び、注文 ID を設定する
    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.getOrderId();
    }

    // ▶ @EventSourcingHandler：支払い処理の事実を新規適用するときと履歴から復元するときに Axon が呼ぶ
    @EventSourcingHandler
    public void on(PaymentProcessedEvent event) {
        // 状態フィールドの更新は不要
    }

    // ▶ @EventSourcingHandler：注文完了の事実を新規適用するときと履歴から復元するときに Axon が呼ぶ
    @EventSourcingHandler
    public void on(OrderCompletedEvent event) {
        // 状態フィールドの更新は不要
    }
}
