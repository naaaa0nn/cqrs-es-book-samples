package org.example.cqrsesbooksamples.chapter10._03;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// 削除済み（旧 10.3）
// ▶ 一つの注文集約の作成と更新を、同じ順序制御の単位として扱う例
// ▶ @Component：Spring が注文の作成と更新を受ける投影を管理する
@Component
// ▶ @ProcessingGroup：Axon が注文の作成と更新の購読を order-projection にまとめる
@ProcessingGroup("order-projection")
public class OrderProjection {

    // ▶ @EventHandler：OrderCreatedEvent を購読し、注文作成を受け取る
    @EventHandler
    public void on(OrderCreatedEvent event) {
        // 同一集約のイベントは同じシャードに割り当てられ
        // 必ず発生順に処理される
    }

    // ▶ @EventHandler：OrderUpdatedEvent を購読し、注文更新を受け取る
    @EventHandler
    public void on(OrderUpdatedEvent event) {
        // このイベントは必ず、同じ注文の
        // OrderCreatedEventの後に処理される
    }
}
