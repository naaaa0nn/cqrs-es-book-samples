// 紙面照合: 7.7
package org.example.cqrsesbooksamples.chapter07._09;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.example.cqrsesbooksamples.chapter07._01.BankTransferRequestedEvent;
import org.example.cqrsesbooksamples.chapter07._01.CreditAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessCompletedEvent;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessAcceptedEvent;
import org.springframework.stereotype.Component;


// ▶ イベントのメタデータで支払いをひも付け、現在状態と履歴を投影する
// ▶ @Component：Spring が追跡投影を生成し、Axon が購読に使えるようにする
@Component
public class PaymentProcessTrackingProjection {
    private final PaymentProcessTrackerRepository repository;

    public PaymentProcessTrackingProjection(PaymentProcessTrackerRepository repository) {
        this.repository = repository;
    }

    // 特定のイベントタイプごとにハンドラを定義
    // ▶ @EventHandler：支払い受付を購読し、追跡状態を STARTED にする
    @EventHandler
    public void on(PaymentProcessAcceptedEvent event, EventMessage<PaymentProcessAcceptedEvent> message) {
        var processId = message.getMetaData().get("processId").toString();
        trackEvent(processId, "STARTED", message);
    }

    // ▶ @EventHandler：カード承認を購読し、追跡状態を CREDIT_ACCEPTED にする
    @EventHandler
    public void on(CreditAcceptedEvent event, EventMessage<CreditAcceptedEvent> message) {
        var processId = message.getMetaData().get("processId").toString();
        trackEvent(processId, "CREDIT_ACCEPTED", message);
    }

    // ▶ @EventHandler：振込依頼を購読し、振込依頼済みの履歴を残す
    @EventHandler
    public void on(BankTransferRequestedEvent event, EventMessage<BankTransferRequestedEvent> message) {
        var processId = message.getMetaData().get("processId").toString();
        trackEvent(processId, "BANK_TRANSFER_REQUESTED", message);
    }

    // ▶ @EventHandler：支払い完了を購読し、追跡状態を COMPLETED にする
    @EventHandler
    public void on(PaymentProcessCompletedEvent event, EventMessage<PaymentProcessCompletedEvent> message) {
        var processId = message.getMetaData().get("processId").toString();
        trackEvent(processId, "COMPLETED", message);
    }

    // ▶ 相関 ID ごとに行を作り、最新状態とイベントの来歴をまとめて保存する
    private void trackEvent(String processId, String status, EventMessage<?> message) {
        var tracker = repository.findById(processId)
            .orElseGet(() -> {
                var newTracker = new PaymentProcessTracker();
                newTracker.setProcessId(processId);
                return newTracker;
            });

        tracker.setCurrentStatus(status);
        tracker.setLastEventId(message.getIdentifier());
        tracker.setLastUpdated(message.getTimestamp());

        tracker.getEvents().add(new TrackedEvent(
            message.getPayloadType().getSimpleName(),
            message.getIdentifier(),
            message.getTimestamp()
        ));

        repository.save(tracker);
    }
}
