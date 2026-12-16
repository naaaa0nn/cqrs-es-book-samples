package org.example.cqrsesbooksamples.chapter08._21;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

// ▶ 注文 ID ごとに照会できる、作成・完了の状態を管理する
/**
 * 注文状況のリードモデル。
 * 金額の業務検証もこのグループで行い、不正な注文はDLQへ退避させる。
 */
// ▶ @Component：Spring が注文状態の投影と照会の受け手を管理する
@Component
// ▶ @ProcessingGroup：Axon がこの投影を order-projection に加え、設定された退避キューを使う
@ProcessingGroup("order-projection")
public class OrderProjection {
    private final OrderStatusRepository repository;

    public OrderProjection(OrderStatusRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：注文作成を購読し、金額を確認してから CREATED の行を作る
    @EventHandler
    public void on(OrderCreatedEvent event) {
        if (event.getAmount() < 0) {
            throw new IllegalArgumentException("INVALID_AMOUNT");
        }
        repository.save(new OrderStatusEntry(event.getOrderId(), OrderStatus.CREATED));
    }

    // ▶ @EventHandler：注文完了を購読し、存在する注文の状態を COMPLETED にする
    @EventHandler
    public void on(OrderCompletedEvent event) {
        repository.findById(event.getOrderId()).ifPresent(entry -> {
            entry.setStatus(OrderStatus.COMPLETED);
            repository.save(entry);
        });
    }

    // ▶ @QueryHandler：Axon が GetOrderStatusQuery を受けるとこの処理を呼び、投影の状態を返す
    @QueryHandler
    public OrderStatus handle(GetOrderStatusQuery query) {
        return repository.findById(query.orderId())
            .map(OrderStatusEntry::getStatus)
            .orElse(null);
    }
}
