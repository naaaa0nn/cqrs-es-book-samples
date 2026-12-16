// 紙面照合: 4.33
package org.example.cqrsesbooksamples.chapter04._37;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;
import org.example.cqrsesbooksamples.chapter04._37.commands.CompleteTransferCommand;
import org.example.cqrsesbooksamples.chapter04._37.commands.CreditAccountCommand;
import org.example.cqrsesbooksamples.chapter04._37.commands.DebitAccountCommand;
import org.example.cqrsesbooksamples.chapter04._37.commands.FailTransferCommand;
import org.example.cqrsesbooksamples.chapter04._37.commands.RefundAccountCommand;
import org.example.cqrsesbooksamples.chapter04._37.events.AccountCreditFailedEvent;
import org.example.cqrsesbooksamples.chapter04._37.events.AccountCreditedEvent;
import org.example.cqrsesbooksamples.chapter04._37.events.AccountDebitFailedEvent;
import org.example.cqrsesbooksamples.chapter04._37.events.AccountDebitedEvent;
import org.example.cqrsesbooksamples.chapter04._37.events.AccountRefundedEvent;

import jakarta.inject.Inject;


// ▶ 口座の処理結果を送金ごとに追い、入金に失敗したときは返金の確認まで進める
// ▶ @Saga：Axon が送金ごとの進捗を持つサーガとして管理する
@Saga
public class TransferProcessingSaga {
    // ▶ @Inject：Spring がサーガに CommandGateway を渡し、口座への依頼を可能にする
    @Inject
    private transient CommandGateway commandGateway;

    private TransferId transferId;
    private AccountId sourceAccountId;
    private AccountId targetAccountId;
    private Money amount;
    private boolean sourceDebited = false;
    private String creditFailureReason;

    // ▶ @StartSaga：送金登録を受け、同じ transferId に関連するサーガがなければ新しく始める
    @StartSaga
    // ▶ @SagaEventHandler：Axon が TransferRegisteredEvent の transferId でサーガを選び、ここを呼ぶ
    @SagaEventHandler(associationProperty = "transferId")
    public void on(TransferRegisteredEvent event) {
        this.transferId = event.transferId();
        this.sourceAccountId = event.sourceAccountId();
        this.targetAccountId = event.targetAccountId();
        this.amount = event.amount();

        // まず送金元から引き落とし
        commandGateway.send(new DebitAccountCommand(
            sourceAccountId, amount, transferId));
    }

    // ▶ @SagaEventHandler：Axon が AccountDebitedEvent の transferId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "transferId")
    public void on(AccountDebitedEvent event) {
        sourceDebited = true;

        // 引き落とし成功後、送金先に入金
        commandGateway.send(new CreditAccountCommand(
            targetAccountId, amount, transferId));
    }

    // ▶ @SagaEventHandler：Axon が AccountCreditedEvent の transferId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "transferId")
    public void on(AccountCreditedEvent event) {
        // 両方成功したら送金完了
        commandGateway.send(
            new CompleteTransferCommand(transferId));
        // ▶ 完了コマンドを送った時点で、この送金のサーガを終了する
        SagaLifecycle.end();
    }

    // ▶ @SagaEventHandler：Axon が AccountDebitFailedEvent の transferId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "transferId")
    public void on(AccountDebitFailedEvent event) {
        // 引き落としが失敗したので、送金失敗として記録する
        commandGateway.send(new FailTransferCommand(
            transferId, event.reason()));
        SagaLifecycle.end();
    }

    // ▶ @SagaEventHandler：Axon が AccountCreditFailedEvent の transferId でサーガを選び、ここを呼ぶ
    @SagaEventHandler(associationProperty = "transferId")
    public void on(AccountCreditFailedEvent event) {
        // 入金が失敗したので、引き落とし済みなら返金し、その記録を待つ
        if (sourceDebited) {
            // ▶ 返金後も入金失敗の理由を使えるよう、サーガの状態に残す
            creditFailureReason = event.reason();
            commandGateway.send(new RefundAccountCommand(
                sourceAccountId, amount, transferId));
            return;
        }
        commandGateway.send(new FailTransferCommand(
            transferId, "入金失敗: " + event.reason()));
        SagaLifecycle.end();
    }

    // ▶ @SagaEventHandler：Axon が AccountRefundedEvent の transferId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "transferId")
    public void on(AccountRefundedEvent event) {
        // 返金の記録を受けて送金失敗を確定
        commandGateway.send(new FailTransferCommand(
            transferId, "入金失敗: " + creditFailureReason));
        // ▶ 返金の事実を受け、失敗コマンドを送ってからサーガを終了する
        SagaLifecycle.end();
    }
}
