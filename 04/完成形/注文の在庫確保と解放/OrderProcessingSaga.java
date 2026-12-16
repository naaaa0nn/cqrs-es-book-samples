// 紙面照合: 4.28
package org.example.cqrsesbooksamples.chapter04._32;

import java.util.ArrayList;
import java.util.List;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.example.cqrsesbooksamples.chapter04._20.InventoryReservationFailedEvent;
import org.example.cqrsesbooksamples.chapter04._20.InventoryReservedEvent;
import org.example.cqrsesbooksamples.chapter04._20.ReleaseInventoryCommand;
import org.example.cqrsesbooksamples.chapter04._20.ReserveInventoryCommand;
import org.example.cqrsesbooksamples.chapter04._29.CancelOrderCommand;
import org.example.cqrsesbooksamples.chapter04._29.CompleteOrderCommand;
import org.example.cqrsesbooksamples.chapter04._29.OrderCreatedEvent;
import org.example.cqrsesbooksamples.chapter04._29.OrderLine;

import jakarta.inject.Inject;


// ▶ 注文ごとに確保を一件ずつ進め、失敗すれば確保済み分の解放を依頼する
// ▶ @Saga：Axon が注文ごとの進捗を持つサーガとして管理する
@Saga
public class OrderProcessingSaga {
    // ▶ @Inject：Spring がサーガに CommandGateway を渡し、注文や在庫への依頼を可能にする
    @Inject
    private transient CommandGateway commandGateway;
    private String orderId;
    private List<OrderLine> remainingLines;
    private List<OrderLine> reservedLines;

    // ▶ @StartSaga：注文作成を受け、同じ orderId に関連するサーガがなければ新しく始める
    @StartSaga
    // ▶ @SagaEventHandler：Axon が OrderCreatedEvent の orderId に対応するサーガでこのメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderCreatedEvent event) {
        this.orderId = event.orderId();
        this.remainingLines = new ArrayList<>(event.orderLines());
        this.reservedLines = new ArrayList<>();

        // 最初の商品の在庫確保を試みる
        requestNextInventoryReservation();
    }

    private void requestNextInventoryReservation() {
        if (remainingLines.isEmpty()) {
            // すべての商品の在庫確保が完了
            commandGateway.send(
                new CompleteOrderCommand(orderId));
            // ▶ 確定コマンドの応答を待たず、この注文のサーガを終了する
            SagaLifecycle.end();
            return;
        }

        var line = remainingLines.get(0);
        // ▶ 先頭の明細だけ依頼し、確保の結果イベントを受けるまで次を送らない
        commandGateway.send(new ReserveInventoryCommand(
            line.productId(),
            line.quantity(),
            orderId
        ));
    }

    // ▶ @SagaEventHandler：Axon が InventoryReservedEvent の orderId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(InventoryReservedEvent event) {
        // 成功した商品を記録
        var reservedLine = remainingLines.remove(0);
        reservedLines.add(reservedLine);

        // 次の商品の在庫確保を試みる
        requestNextInventoryReservation();
    }

    // ▶ @SagaEventHandler：InventoryReservationFailedEvent の orderId でサーガを選び、Axon がここを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(InventoryReservationFailedEvent event) {
        // いずれかの商品で在庫確保に失敗した場合、
        // すでに確保した在庫をすべて解放
        for (var line : reservedLines) {
            commandGateway.send(new ReleaseInventoryCommand(
                line.productId(),
                orderId
            ));
        }

        // 注文をキャンセル
        // ▶ 解放の結果を待たずに取消を指示し、その後サーガを終了する
        commandGateway.send(
            new CancelOrderCommand(orderId));
        SagaLifecycle.end();
    }
}
