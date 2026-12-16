// 紙面照合: 6.27
package org.example.cqrsesbooksamples.chapter06._34;

import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ リストと一緒に登録される項目を、固有の ID と履歴を持つ集約として扱う
// ▶ @Aggregate：Axon が項目を自身のイベント履歴を持つ集約として登録する
@Aggregate
public class TodoItemAggregate {

    // ▶ @AggregateIdentifier：Axon がこの項目集約を識別する ID に itemId を使う
    @AggregateIdentifier
    private String itemId;

    // ▶ Axon が作成済みの項目を履歴から復元するとき、初めに空の集約を作るために使う
    protected TodoItemAggregate() {}

    // createNewのファクトリから呼ばれ、自分の生成イベントを自分で積む
    public TodoItemAggregate(String itemId, String todoListId, String text) {
        // ▶ 項目のコンストラクタを抜けた直後に Axon が on を呼ぶ。履歴はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(new TodoItemCreatedEvent(itemId, todoListId, text));
    }

    // ▶ @EventSourcingHandler：Axon が TodoItemCreatedEvent の新規適用時と履歴からの復元時に呼び、項目IDを設定する
    @EventSourcingHandler
    public void on(TodoItemCreatedEvent event) {
        this.itemId = event.itemId();
    }
}
