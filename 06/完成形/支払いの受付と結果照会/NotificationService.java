// 紙面照合: 6.15
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.axonframework.modelling.command.Repository;
import org.springframework.stereotype.Service;


// ▶ 完了通知の依頼を受け、支払いを読み出して通知済みイベントを公開する
// ▶ @Service：Spring が通知サービスを管理し、イベント送信口と集約リポジトリを渡す
@Service
public record NotificationService(
    EventGateway eventGateway,
    Repository<PaymentProcessAggregateAdapter> paymentAggregateRepository
) {
    // ▶ @CommandHandler：Axon が SendPaymentCompletionNotificationCommand を受け、通知サービスを呼ぶ
    @CommandHandler
    public void handle(SendPaymentCompletionNotificationCommand command) {
        // ▶ 通知に含める口座 ID を得るため、依頼の支払い ID で集約を読み出す
        paymentAggregateRepository.load(command.paymentProcessId().asString())
                .execute(adapter -> {
                    var payment = adapter.getAggregate();
                    // Call http client to send notification.
                    eventGateway.publish(new PaymentCompletionNotifiedEvent(
                        command.paymentProcessId(),
                        payment.accountId()
                    ));
                });
    }
}
