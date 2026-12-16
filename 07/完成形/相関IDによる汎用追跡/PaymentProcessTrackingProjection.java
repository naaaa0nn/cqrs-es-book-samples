// 紙面照合: 7.8
package org.example.cqrsesbooksamples.chapter07._10;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.example.cqrsesbooksamples.chapter07._01.BankTransferRequestedEvent;
import org.example.cqrsesbooksamples.chapter07._01.CreditAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessCompletedEvent;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07._09.PaymentProcessTracker;
import org.example.cqrsesbooksamples.chapter07._09.PaymentProcessTrackerRepository;
import org.example.cqrsesbooksamples.chapter07._09.TrackedEvent;
import org.springframework.stereotype.Component;


// ▶ イベント型を限定せず、同じ相関 ID の事実を一つの追跡履歴に集める
// ▶ @Component：Spring が相関 ID で集約する追跡投影を管理する
@Component
public class PaymentProcessTrackingProjection {
    private final PaymentProcessTrackerRepository repository;

    public PaymentProcessTrackingProjection(PaymentProcessTrackerRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：Axon がイベント型を限定せず、この購読メソッドにメタデータごと渡す
    @EventHandler
    public <T> void onPaymentEvent(T event, EventMessage<T> message) {
        var processId = message.getMetaData().get("processId");
        if (processId == null) {
            return; // プロセスIDがないイベントは無視
        }

        var status = deriveStatus(event);
        trackEvent(processId.toString(), status, message);
    }

    // ▶ 既知の事実は進捗に変換し、他の事実も UNKNOWN として履歴に残す
    private String deriveStatus(Object event) {
        return switch (event) {
            case PaymentProcessAcceptedEvent e -> "STARTED";
            case CreditAcceptedEvent e -> "CREDIT_ACCEPTED";
            case BankTransferRequestedEvent e -> "BANK_TRANSFER_REQUESTED";
            case PaymentProcessCompletedEvent e -> "COMPLETED";
            default -> "UNKNOWN";
        };
    }

    // ▶ 相関 ID ごとの追跡行に最新状態とイベントの来歴をまとめて保存する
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
