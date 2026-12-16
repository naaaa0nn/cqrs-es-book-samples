package org.example.cqrsesbooksamples.chapter07._07;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.messaging.MetaData;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07.support.AccountId;
import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;
import org.example.cqrsesbooksamples.chapter07.support.StartPaymentCommand;

// 削除済み（旧 7.7）
// ▶ 開始依頼を受け、依頼時のメタデータを付けて支払い受付を記録する
// ▶ @Aggregate：Axon が支払い集約の受け口と復元方法を登録する
@Aggregate
public class PaymentProcessAggregateAdapter {
    // ▶ @AggregateIdentifier：Axon が集約の ID として paymentProcessId を使い、受付の履歴を特定する
    @AggregateIdentifier
    private PaymentProcessId paymentProcessId;

    // ▶ Axon が受付の履歴を読むとき、まず空の支払い集約を作るために使う
    protected PaymentProcessAggregateAdapter() {
    }

    // ▶ @CommandHandler：StartPaymentCommand が届くと Axon がこのコンストラクタで集約を作る
    @CommandHandler
    public PaymentProcessAggregateAdapter(StartPaymentCommand command, MetaData metaData) {
        var accountId = new AccountId(command.accountId());
        var paymentProcessId = command.processId() == null
            ? new PaymentProcessId()
            : new PaymentProcessId(command.processId().toString());
        var event = new PaymentProcessAcceptedEvent(
            paymentProcessId,
            accountId,
            command.amount(),
            command.paymentMethod()
        );
        // ▶ コマンドのメタデータを受付の事実に引き継ぐ
        // ▶ 受付はコンストラクタを抜けた直後に状態へ反映され、保存はコマンド処理のコミットで確定する
        apply(event, metaData);
    }

    // ▶ @EventSourcingHandler：受付の新規適用時と履歴からの復元時に Axon が呼び、集約 ID を設定する
    @EventSourcingHandler
    public void on(PaymentProcessAcceptedEvent event) {
        this.paymentProcessId = event.paymentProcessId();
    }
}
