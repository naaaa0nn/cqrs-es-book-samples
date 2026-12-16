// 紙面照合: 4.24
package org.example.cqrsesbooksamples.chapter04._28;

import java.util.concurrent.CompletableFuture;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.example.cqrsesbooksamples.chapter04._20.GetInventoryQuery;
import org.example.cqrsesbooksamples.chapter04._20.InventoryQueryResult;
import org.example.cqrsesbooksamples.chapter04._27.InsufficientInventoryException;
import org.example.cqrsesbooksamples.chapter04._29.CreateOrderCommand;
import org.springframework.stereotype.Component;


// ▶ 注文依頼を受け、在庫の照会を通過した明細を注文作成に渡す
// ▶ @Component：Spring が依頼ハンドラを管理し、Axon が受け手として登録できる
@Component
public class OrderCommandHandler {
    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    public OrderCommandHandler(CommandGateway commandGateway, QueryGateway queryGateway) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
    }

    // ▶ @CommandHandler：Axon が CreateOrderRequestCommand を受け、集約の外でこのメソッドを呼ぶ
    @CommandHandler
    public String handle(CreateOrderRequestCommand command) {
        // すべての注文明細の在庫を確認
        var inventoryQueries = command.orderLines().stream()
            .map(line -> new GetInventoryQuery(line.productId()))
            .map(query -> queryGateway.query(query, InventoryQueryResult.class))
            .toList();

        // すべての在庫確認が完了するのを待つ
        CompletableFuture.allOf(inventoryQueries.toArray(CompletableFuture[]::new))
            .thenAccept(v -> {
                for (int i = 0; i < inventoryQueries.size(); i++) {
                    var inventory = inventoryQueries.get(i).join();
                    var line = command.orderLines().get(i);
                    // ▶ ここで見るのは投影上の入庫数。引き当ての可否は後で在庫集約が決める
                    if (inventory.quantity() < line.quantity()) {
                        throw new InsufficientInventoryException(line.productId());
                    }
                }
            }).join();

        // 在庫が十分にある場合、注文作成コマンドを発行
        // ▶ 注文作成コマンドの結果を待って返す。在庫の確保完了は別の処理
        return commandGateway.sendAndWait(
            new CreateOrderCommand(command.orderLines()));
    }
}
