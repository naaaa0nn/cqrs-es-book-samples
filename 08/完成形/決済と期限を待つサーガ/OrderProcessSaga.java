package org.example.cqrsesbooksamples.chapter08._11;

import java.time.Duration;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.scheduling.EventScheduler;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;

import jakarta.inject.Inject;

// ▶ 支払済みかを覚え、期限通知で注文を取り消すかを判断するサーガ
/**
 * 注文の作成から出荷までを取りまとめるサガ。
 * 支払いには30分の期限があり、超過すると注文をキャンセルする。
 */
// ▶ @Saga：Axon が注文のイベントを受けるサーガとして登録する
@Saga
public class OrderProcessSaga {
    private static final Duration PAYMENT_TIMEOUT = Duration.ofMinutes(30);

    // ▶ @Inject：Spring が作成・復元時のサーガに CommandGateway を渡す
    @Inject
    private transient CommandGateway commandGateway;

    // ▶ @Inject：Spring が作成・復元時のサーガに期限通知を予約する EventScheduler を渡す
    @Inject
    private transient EventScheduler eventScheduler;

    private String orderId;
    private boolean paymentCompleted;

    // ▶ @StartSaga：注文作成に関連するサーガがなければ、Axon が新しく始める
    @StartSaga
    // ▶ @SagaEventHandler：Axon が作成された注文の orderId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderCreatedEvent event) {
        this.orderId = event.orderId();
        // ▶ 決済結果をここでは待たず、指定時間後に期限の事実が届くよう予約する
        commandGateway.send(new ProcessPaymentCommand(event.orderId(), event.amount()));
        eventScheduler.schedule(PAYMENT_TIMEOUT, new OrderPaymentDeadlineExpired(event.orderId()));
    }

    // ▶ @SagaEventHandler：Axon が決済完了の orderId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(PaymentCompletedEvent event) {
        this.paymentCompleted = true;
        commandGateway.send(new ShipOrderCommand(event.orderId()));
    }

    // ▶ @SagaEventHandler：Axon が出荷済みの orderId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderShippedEvent event) {
        SagaLifecycle.end();
    }

    // ▶ @SagaEventHandler：Axon が決済失敗の orderId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(PaymentFailedEvent event) {
        // ▶ 在庫の解放と顧客への通知を依頼して、サーガを終える
        commandGateway.send(new ReleaseInventoryCommand(event.orderId()));
        commandGateway.send(new NotifyCustomerOfFailureCommand(event.orderId()));
        SagaLifecycle.end();
    }

    // ▶ @SagaEventHandler：Axon が期限通知の orderId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderPaymentDeadlineExpired event) {
        // ▶ 期限通知を処理する時点で決済完了を受信済みなら、取消を見送る
        if (paymentCompleted) {
            return;
        }
        commandGateway.send(new CancelOrderCommand(event.orderId()));
        SagaLifecycle.end();
    }
}
