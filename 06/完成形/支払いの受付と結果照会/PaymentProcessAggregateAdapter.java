// 紙面照合: 6.3, 6.13
package org.example.cqrsesbooksamples.chapter06._01;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.messaging.MetaData;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 支払いの開始・完了を PaymentProcess に判断させ、事実を履歴につなぐ
// ▶ @Aggregate：Axon が支払いコマンドの受け手と履歴の復元先として登録する
@Aggregate
public class PaymentProcessAggregateAdapter {
    private PaymentProcess paymentProcess;

    // ▶ @AggregateIdentifier：Axon がこの支払い集約を識別する ID に PaymentProcessId を使う
    @AggregateIdentifier
    public PaymentProcessId paymentProcessId() {
        if (paymentProcess == null) {
            return null;
        }
        return paymentProcess.paymentProcessId();
    }

    public PaymentProcess getAggregate() {
        return paymentProcess;
    }

    // ▶ Axon が履歴から支払いを復元するとき、初めに空の集約を作るために使う
    protected PaymentProcessAggregateAdapter() {
    }


    // ▶ @CommandHandler：Axon が StartPaymentCommand を受け、このコンストラクタで支払い集約を作る
    @CommandHandler
    public PaymentProcessAggregateAdapter(StartPaymentCommand command) {
        var accountId = new AccountId(command.accountId());
        var paymentProcessId = command.processId() == null
            ? new PaymentProcessId()
            : new PaymentProcessId(command.processId().toString());
        var event = PaymentProcess.create(
            paymentProcessId,
            accountId,
            command.amount(),
            command.paymentMethod()
        );
        // ▶ コンストラクタを抜けた直後に on が受付を反映し、コマンド処理のコミットで履歴が確定する
        // ▶ 後続の処理が参照できるよう、支払い ID はイベントのメタデータにも載せる
        apply(event, MetaData.with("processId", event.paymentProcessId().value()));
    }


    // ▶ @CommandHandler：Axon が CompletePaymentProcessCommand を受け、復元した支払いでこのメソッドを呼ぶ
    @CommandHandler
    public void handle(CompletePaymentProcessCommand command) {
        var event = paymentProcess.complete();
        // ▶ ここで完了を反映し、コマンド処理のコミットで履歴が確定する
        AggregateLifecycle.apply(event);
    }

    // ▶ @EventSourcingHandler：Axon が PaymentProcessEvent の新規適用時と履歴からの復元時に呼び、支払い状態を更新する
    @EventSourcingHandler
    public void on(PaymentProcessEvent event) {
        if (paymentProcess != null) {
            paymentProcess = paymentProcess.applyEvent(event);
        } else {
            if (event instanceof PaymentProcessAcceptedEvent started) {
                paymentProcess = PaymentProcess.applyEvent(started);
            } else {
                throw new IllegalStateException("Expected PaymentProcessAcceptedEvent");
            }
        }
    }
}
