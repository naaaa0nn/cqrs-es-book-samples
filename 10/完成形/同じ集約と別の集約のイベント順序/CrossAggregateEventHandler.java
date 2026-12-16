package org.example.cqrsesbooksamples.chapter10._01;

import org.axonframework.eventhandling.EventHandler;

// 削除済み（旧 10.2）
// 異なる集約からのイベントは順序が保証されない
// ▶ 注文と決済を別々の集約が記録したときの購読口を示す例
public class CrossAggregateEventHandler {
    // ▶ @EventHandler：Axon が注文作成を購読する処理として、このメソッドを呼ぶ
    @EventHandler
    public void handle(OrderCreatedEvent event) {
        // このイベントと
    }

    // ▶ @EventHandler：Axon が決済処理済みを購読する処理として、このメソッドを呼ぶ
    @EventHandler
    public void handle(PaymentProcessedEvent event) {
        // このイベントの順序は
        // 必ずしも発生順と一致しない
    }
}
