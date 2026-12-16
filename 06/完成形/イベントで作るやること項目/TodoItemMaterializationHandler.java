// 紙面照合: 6.25
package org.example.cqrsesbooksamples.chapter06._30;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ リストに追加された項目を、別の項目集約として作るよう依頼する
// ▶ @Component：Spring が作成依頼ハンドラを管理し、CommandGateway を渡す
@Component
public record TodoItemMaterializationHandler(CommandGateway commandGateway) {
    // ▶ @EventHandler：Axon が TodoListItemAddedEvent を配信すると呼ばれ、項目の作成を依頼する
    @EventHandler
    public void on(TodoListItemAddedEvent event) {
        // ▶ 元の項目 ID のまま送信し、ここでは作成コマンドの完了を待たない
        commandGateway.send(
            new CreateTodoItemCommand(event.itemId(), event.todoListId(), event.text()));
    }
}
