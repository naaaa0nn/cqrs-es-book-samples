// 紙面照合: 6.27
package org.example.cqrsesbooksamples.chapter06._34;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 一回のリスト登録から、リストと初期項目それぞれの履歴を作る
// ▶ @Aggregate：Axon がリスト登録の受け手と履歴の復元先として登録する
@Aggregate
public class TodoListAggregate {

    // ▶ @AggregateIdentifier：Axon がこのリスト集約を識別する ID に todoListId を使う
    @AggregateIdentifier
    private String todoListId;
    private List<String> itemIds;

    // ▶ Axon が履歴から一括登録済みのリストを復元するとき、初めに空の集約を作るために使う
    protected TodoListAggregate() {}

    // ▶ @CommandHandler：Axon が RegisterTodoListCommand を受け、このコンストラクタで一括登録する
    @CommandHandler
    public TodoListAggregate(RegisterTodoListCommand command) throws Exception {
        var todoListId = UUID.randomUUID().toString();
        // ▶ Axon はリストのコンストラクタを抜けた直後にリスト側の事実を反映する
        // ▶ リストと項目の履歴は、コマンド処理のコミットで一緒に確定する
        AggregateLifecycle.apply(new TodoListCreatedEvent(todoListId, command.date()));
        for (var text : command.itemTexts()) {
            // ▶ 同じ項目 ID をリスト側と項目側の履歴に残して関連をつなぐ
            var itemId = UUID.randomUUID().toString();
            AggregateLifecycle.apply(new TodoListItemAddedEvent(todoListId, itemId, text));
            // 同じUnit of Workの中でやること集約を直接生成する
            AggregateLifecycle.createNew(TodoItemAggregate.class,
                () -> new TodoItemAggregate(itemId, todoListId, text));
        }
    }

    // ▶ @EventSourcingHandler：Axon が TodoListCreatedEvent の新規適用時と履歴からの復元時に呼び、リストを初期化する
    @EventSourcingHandler
    public void on(TodoListCreatedEvent event) {
        this.todoListId = event.todoListId();
        this.itemIds = new ArrayList<>();
    }

    // ▶ @EventSourcingHandler：Axon が TodoListItemAddedEvent の新規適用時と履歴からの復元時に呼び、項目IDを足す
    @EventSourcingHandler
    public void on(TodoListItemAddedEvent event) {
        this.itemIds.add(event.itemId());
    }
}
