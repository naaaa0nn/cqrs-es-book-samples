package org.example.cqrsesbooksamples.chapter08._15;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 注文・決済・出荷の事実を、注文 ID ごとの照会行にまとめる
// ▶ @Component：Spring が注文概要の投影を管理する
@Component
public class OrderSummaryProjection {
    private final OrderSummaryRepository repository;

    public OrderSummaryProjection(OrderSummaryRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：注文作成を購読し、金額を持つ注文概要を作る
    @EventHandler
    public void on(OrderCreatedEvent event) {
        var summary = new OrderSummary(event.orderId());
        summary.setAmount(event.amount());
        repository.save(summary);
    }

    // ▶ @EventHandler：決済完了を購読し、既存の注文概要を支払済みにする
    @EventHandler
    public void on(PaymentCompletedEvent event) {
        var summary = repository.findById(event.orderId()).orElseThrow();
        summary.setPaymentCompleted(true);
        repository.save(summary);
    }

    // ▶ @EventHandler：出荷済みを購読し、既存の注文概要を SHIPPED に進める
    @EventHandler
    public void on(OrderShippedEvent event) {
        var summary = repository.findById(event.orderId()).orElseThrow();
        summary.setStatus(OrderStatus.SHIPPED);
        repository.save(summary);
    }
}
