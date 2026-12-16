// 紙面照合: 7.2
package org.example.cqrsesbooksamples.chapter07._01;

import java.time.LocalDateTime;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 支払いの事実から、その ID で照会できる現在状態を作る
// ▶ @Component：Spring が状態投影を生成し、Axon が購読に使えるようにする
@Component
public class PaymentProcessStatusProjection {
    private final PaymentProcessStatusRepository repository;

    public PaymentProcessStatusProjection(PaymentProcessStatusRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：支払い受付を購読し、状態行を STARTED で作る
    @EventHandler
    public void on(PaymentProcessAcceptedEvent event) {
        var status = new PaymentProcessStatus();
        status.setProcessId(event.paymentProcessId().value());
        status.setCurrentState(PaymentProcessState.STARTED);
        status.setLastUpdated(LocalDateTime.now());
        repository.save(status);
    }

    // ▶ @EventHandler：カード承認を購読し、受付済みの行を承認済みに進める
    @EventHandler
    public void on(CreditAcceptedEvent event) {
        var status = repository.findById(event.paymentProcessId().value())
            .orElseThrow();
        status.setCurrentState(PaymentProcessState.CREDIT_ACCEPTED);
        status.setLastUpdated(LocalDateTime.now());
        repository.save(status);
    }

    // ▶ @EventHandler：振込依頼を購読し、受付済みの行を振込依頼済みに進める
    @EventHandler
    public void on(BankTransferRequestedEvent event) {
        var status = repository.findById(event.paymentProcessId().value())
            .orElseThrow();
        status.setCurrentState(PaymentProcessState.BANK_TRANSFER_REQUESTED);
        status.setLastUpdated(LocalDateTime.now());
        repository.save(status);
    }

    // ▶ @EventHandler：支払い完了を購読し、受付済みの行を完了に進める
    @EventHandler
    public void on(PaymentProcessCompletedEvent event) {
        var status = repository.findById(event.paymentProcessId().value())
            .orElseThrow();
        status.setCurrentState(PaymentProcessState.COMPLETED);
        status.setLastUpdated(LocalDateTime.now());
        repository.save(status);
    }
}
