package org.example.cqrsesbooksamples.chapter07._18;

import org.axonframework.eventhandling.EventHandler;
import org.example.cqrsesbooksamples.chapter07._16.OrderCreatedEvent;
import org.springframework.stereotype.Component;

// 削除済み（旧 7.18）
// 避けるべき実装：決済システムが注文システムのイベントをハンドリング
// ▶ 決済側の入口に注文側の型が現れ、注文イベントの契約を共有する例
// ▶ @Component：Spring が注文イベントを受ける決済側の部品を管理する
@Component
public class PaymentEventHandler {
    // ▶ @EventHandler：Axon が発行済みの OrderCreatedEvent を受けるとこの処理を呼ぶ
    @EventHandler
    public void on(OrderCreatedEvent event) {  // 注文システムのイベントに依存
        // 処理
    }
}
