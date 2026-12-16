package org.example.cqrsesbooksamples.chapter06._30;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// ▶ やることリストを登録し、締めるまで項目の追加を受け付ける
// ▶ @Aggregate：Axon がリストのコマンドの受け手と履歴の復元先として登録する
@Aggregate
public class TodoListAggregate {

    // ▶ @AggregateIdentifier：Axon がこのリスト集約を識別する ID に todoListId を使う
    @AggregateIdentifier
    private String todoListId;
    private TodoListStatus status;
    private List<String> itemIds;

    // ▶ Axon が履歴からリストを復元するとき、初めに空の集約を作るために使う
    protected TodoListAggregate() {}

    // 削除済み（旧 6.31）
    // ▶ @CommandHandler：Axon が RegisterTodoListCommand を受け、このコンストラクタでリストを作る
    @CommandHandler
    public TodoListAggregate(RegisterTodoListCommand command) {
        var todoListId = UUID.randomUUID().toString();
        // ▶ コンストラクタを抜けた直後に、作成と初期項目の追加を順に反映する
        // ▶ それらの履歴はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(new TodoListCreatedEvent(todoListId, command.date()));
        for (var text : command.itemTexts()) {
            AggregateLifecycle.apply(
                new TodoListItemAddedEvent(todoListId, UUID.randomUUID().toString(), text));
        }
    }

    // 削除済み（旧 6.31）
    // ▶ @CommandHandler：Axon が AddTodoItemCommand を受け、復元したリストでこのメソッドを呼ぶ
    @CommandHandler
    public void handle(AddTodoItemCommand command) {
        if (status == TodoListStatus.CLOSED) {
            throw new IllegalStateException("締めたリストにはやることを追加できません");
        }
        // ▶ ここで項目追加を反映し、コマンド処理のコミットで履歴が確定する
        AggregateLifecycle.apply(
            new TodoListItemAddedEvent(todoListId, UUID.randomUUID().toString(), command.text()));
    }

    // ▶ @EventSourcingHandler：Axon が TodoListCreatedEvent の新規適用時と履歴からの復元時に呼び、リストを開く
    @EventSourcingHandler
    public void on(TodoListCreatedEvent event) {
        this.todoListId = event.todoListId();
        this.status = TodoListStatus.OPEN;
        this.itemIds = new ArrayList<>();
    }

    // 削除済み（旧 6.31）
    // ▶ @EventSourcingHandler：Axon が TodoListItemAddedEvent の新規適用時と履歴からの復元時に呼び、項目IDを足す
    @EventSourcingHandler
    public void on(TodoListItemAddedEvent event) {
        this.itemIds.add(event.itemId());
    }

    // ▶ @CommandHandler：Axon が CloseTodoListCommand を受け、復元したリストでこのメソッドを呼ぶ
    @CommandHandler
    public void handle(CloseTodoListCommand command) {
        // ▶ 締め済みなら新しい履歴を足さず、同じ依頼を終える
        if (status == TodoListStatus.CLOSED) {
            return;
        }
        AggregateLifecycle.apply(new TodoListClosedEvent(todoListId));
    }

    // ▶ @EventSourcingHandler：Axon が TodoListClosedEvent の新規適用時と履歴からの復元時に呼び、リストを締める
    @EventSourcingHandler
    public void on(TodoListClosedEvent event) {
        this.status = TodoListStatus.CLOSED;
    }
}
