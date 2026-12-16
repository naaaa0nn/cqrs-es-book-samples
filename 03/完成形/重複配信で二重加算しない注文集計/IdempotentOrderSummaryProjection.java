// 紙面照合: 3.49
package org.example.cqrsesbooksamples.chapter03._66;

import org.axonframework.eventhandling.EventHandler;

// ▶ 注文成立を月別の件数と金額に反映し、以前に処理した配信を見分ける
public class IdempotentOrderSummaryProjection {
    private final OrderSummaryRepository orderSummaryRepository;
    private final ProcessedEventRepository processedEventRepository;

    public IdempotentOrderSummaryProjection(OrderSummaryRepository orderSummaryRepository,
                                            ProcessedEventRepository processedEventRepository) {
        this.orderSummaryRepository = orderSummaryRepository;
        this.processedEventRepository = processedEventRepository;
    }


    // ▶ @EventHandler：Axon が OrderPlacedEvent を購読すると呼び、未処理なら注文集計に反映する
    @EventHandler
    public void on(OrderPlacedEvent event) {
        // すでに処理済みかチェック
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;  // すでに処理済みなのでスキップ
        }

        // 処理を実行
        // ▶ 注文が属する月を使って、既存の集計先を特定する
        var summary = orderSummaryRepository.findByMonth(event.orderMonth());
        summary.incrementOrderCount();
        summary.addAmount(event.amount());
        orderSummaryRepository.save(summary);

        // 処理済みとして記録
        processedEventRepository.save(new ProcessedEvent(event.eventId()));
    }
}
