// 紙面照合: 7.12
package org.example.cqrsesbooksamples.chapter07._14;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.example.cqrsesbooksamples.chapter07._01.CreditAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessAcceptedEvent;
import org.example.cqrsesbooksamples.chapter07._01.PaymentProcessCompletedEvent;
import org.example.cqrsesbooksamples.chapter07.support.CancelPaymentProcessCommand;
import org.example.cqrsesbooksamples.chapter07.support.CompletePaymentProcessCommand;
import org.example.cqrsesbooksamples.chapter07.support.ExecuteCreditPaymentCommand;
import org.example.cqrsesbooksamples.chapter07.support.CreditRejectedEvent;
import org.example.cqrsesbooksamples.chapter07.support.NotificationPaymentExecutionSentEvent;
import org.example.cqrsesbooksamples.chapter07.support.SendPaymentCompletionNotificationCommand;
import org.example.cqrsesbooksamples.chapter07.support.PaymentMethod;
import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;
import org.example.cqrsesbooksamples.chapter07.support.RequestBankTransferCommand;

import jakarta.inject.Inject;


// ▶ 決済の手配から完了通知まで、支払いごとに次の依頼を出すサーガ
// ▶ @Saga：Axon が支払いのイベントを受けるサーガとして登録する
@Saga
public class PaymentProcessSaga {
    // ▶ @Inject：Spring が作成・復元時のサーガに CommandGateway を渡す
    @Inject
    private transient CommandGateway commandGateway;
    private PaymentProcessId processId;

    // ▶ @StartSaga：支払い受付に関連するサーガがなければ、Axon が新しく始める
    @StartSaga
    // ▶ @SagaEventHandler：Axon が受付の paymentProcessId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "paymentProcessId")
    public void on(PaymentProcessAcceptedEvent event) {
        this.processId = event.paymentProcessId();
        // ▶ 決済方式に合わせて依頼を送り、ここでは応答を待たない
        if (event.paymentMethod() == PaymentMethod.CREDIT) {
            commandGateway.send(new ExecuteCreditPaymentCommand(
                processId, event.accountId(), event.amount()));
        } else {
            commandGateway.send(new RequestBankTransferCommand(
                processId, event.accountId(), event.amount()));
        }
    }

    // ▶ @SagaEventHandler：Axon がカード承認の paymentProcessId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "paymentProcessId")
    public void on(CreditAcceptedEvent event) {
        commandGateway.send(
            new CompletePaymentProcessCommand(processId));
    }

    // ▶ @SagaEventHandler：Axon が支払い完了の paymentProcessId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "paymentProcessId")
    public void on(PaymentProcessCompletedEvent event) {
        commandGateway.send(
            new SendPaymentCompletionNotificationCommand(processId));
    }

    // ▶ @SagaEventHandler：Axon が通知済みの paymentProcessId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "paymentProcessId")
    public void on(NotificationPaymentExecutionSentEvent event) {
        SagaLifecycle.end();
    }

    // ▶ @SagaEventHandler：Axon がカード拒否の paymentProcessId でサーガを探し、このメソッドを呼ぶ
    @SagaEventHandler(associationProperty = "paymentProcessId")
    public void on(CreditRejectedEvent event) {
        commandGateway.send(new CancelPaymentProcessCommand(
            processId, "クレジットカード決済が拒否されました"));
        // ▶ 取消を依頼したら、結果を待たずにサーガを終える
        SagaLifecycle.end();
    }
}
