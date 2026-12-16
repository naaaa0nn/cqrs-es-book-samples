// 紙面照合: 6.26
package org.example.cqrsesbooksamples.chapter06._30;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 一つのやること項目を扱い、同じ項目の作成を二重に記録しない
// ▶ @Aggregate：Axon が項目作成コマンドの受け手と履歴の復元先として登録する
@Aggregate
public class TodoItemAggregate {

    // ▶ @AggregateIdentifier：Axon がこの項目集約を識別する ID に itemId を使う
    @AggregateIdentifier
    private String itemId;
    private boolean created;

    // ▶ Axon が項目を新規作成するときや履歴から復元するとき、初めに空の集約を作るために使う
    protected TodoItemAggregate() {}

    // ▶ @CommandHandler：Axon が CreateTodoItemCommand を受け、対象の項目でこのメソッドを呼ぶ
    @CommandHandler
    // ▶ @CreationPolicy：Axon は項目集約がなければ作り、あれば復元して作成の依頼を渡す
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(CreateTodoItemCommand command) {
        // ▶ 作成済みなら同じ依頼を受けても新たなイベントは積まない
        if (created) {
            return;
        }
        AggregateLifecycle.apply(
            new TodoItemCreatedEvent(command.itemId(), command.todoListId(), command.text()));
    }

    // ▶ @EventSourcingHandler：Axon が TodoItemCreatedEvent の新規適用時と履歴からの復元時に呼び、項目を作成済みにする
    @EventSourcingHandler
    public void on(TodoItemCreatedEvent event) {
        this.itemId = event.itemId();
        this.created = true;
    }
}
