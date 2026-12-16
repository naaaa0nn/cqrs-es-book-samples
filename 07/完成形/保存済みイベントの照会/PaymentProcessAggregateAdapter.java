// 紙面照合: 7.5
package org.example.cqrsesbooksamples.chapter07._06;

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


// ▶ 開始依頼を受け、後から相関 ID で探せる受付の事実を残す
// ▶ @Aggregate：Axon が支払い集約の受け口と復元方法を登録する
@Aggregate
public class PaymentProcessAggregateAdapter {
    // ▶ @AggregateIdentifier：Axon が集約の ID として paymentProcessId を使い、支払いの履歴を特定する
    @AggregateIdentifier
    private PaymentProcessId paymentProcessId;

    // ▶ Axon が履歴から支払いを復元するとき、まず空の集約を作るために使う
    protected PaymentProcessAggregateAdapter() {
    }

    // ▶ @CommandHandler：StartPaymentCommand が届くと Axon がこのコンストラクタで集約を作る
    @CommandHandler
    public PaymentProcessAggregateAdapter(StartPaymentCommand command) {
        var accountId = new AccountId(command.accountId());
        // 呼び出し元が採番済みなら引き継ぎ、なければ集約が採番する
        var paymentProcessId = command.processId() == null
            ? new PaymentProcessId()
            : new PaymentProcessId(command.processId().toString());
        var event = new PaymentProcessAcceptedEvent(
            paymentProcessId,
            accountId,
            command.amount(),
            command.paymentMethod()
        );
        // イベント発行時にプロセスIDをメタデータとして付与
        // ▶ 受付はコンストラクタを抜けた直後に状態へ反映され、保存はコマンド処理のコミットで確定する
        apply(event, MetaData.with("processId", event.paymentProcessId().value()));
    }

    // ▶ @EventSourcingHandler：受付の新規適用時と履歴からの復元時に Axon が呼び、集約 ID を設定する
    @EventSourcingHandler
    public void on(PaymentProcessAcceptedEvent event) {
        this.paymentProcessId = event.paymentProcessId();
    }
}
