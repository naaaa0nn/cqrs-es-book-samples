package org.example.cqrsesbooksamples.chapter06._24;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.example.cqrsesbooksamples.chapter06._01.CreditRejectedEvent;
import org.example.cqrsesbooksamples.chapter06._01.PaymentProcessCompletedEvent;
import org.example.cqrsesbooksamples.chapter06._01.PaymentProcessAcceptedEvent;
import org.springframework.stereotype.Component;

// ▶ 受付・完了・カード拒否の事実を、支払い ID ごとの照会状態に写す
/**
 * 同期返却用に決済の進行状況を保持し、subscriptionQuery へ更新を流すプロジェクション。
 */
// ▶ @Component：Spring が支払い状態の投影を管理し、更新の送信口を渡す
@Component
public class PaymentStatusProjection {
    private final QueryUpdateEmitter updateEmitter;
    private final Map<String, PaymentStatus> statuses = new ConcurrentHashMap<>();

    public PaymentStatusProjection(QueryUpdateEmitter updateEmitter) {
        this.updateEmitter = updateEmitter;
    }

    // ▶ @EventHandler：Axon が PaymentProcessAcceptedEvent を配信すると呼ばれ、照会を PENDING にする
    @EventHandler
    public void on(PaymentProcessAcceptedEvent event) {
        update(event.paymentProcessId().value(), PaymentStatus.PENDING);
    }

    // ▶ @EventHandler：Axon が PaymentProcessCompletedEvent を配信すると呼ばれ、照会を COMPLETED にする
    @EventHandler
    public void on(PaymentProcessCompletedEvent event) {
        update(event.paymentProcessId().value(), PaymentStatus.COMPLETED);
    }

    // ▶ @EventHandler：Axon が CreditRejectedEvent を配信すると呼ばれ、照会を FAILED にする
    @EventHandler
    public void on(CreditRejectedEvent event) {
        update(event.paymentProcessId().value(), PaymentStatus.FAILED);
    }

    private void update(String processId, PaymentStatus status) {
        statuses.put(processId, status);
        // ▶ 同じ支払い ID を待つ購読先にだけ、状態の変化を届ける
        updateEmitter.emit(PaymentStatusQuery.class,
            query -> query.processId().toString().equals(processId),
            status);
    }

    // ▶ @QueryHandler：Axon が PaymentStatusQuery を受けると呼び、状態を返す。未反映なら PENDING
    @QueryHandler
    public PaymentStatus handle(PaymentStatusQuery query) {
        return statuses.getOrDefault(query.processId().toString(), PaymentStatus.PENDING);
    }
}
