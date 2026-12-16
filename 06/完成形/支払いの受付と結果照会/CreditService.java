// 紙面照合: 6.7
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.stereotype.Service;


// ▶ 一回のカード決済を呼び、API 呼び出しの失敗と決済の可否を分けて公開する
// ▶ @Service：Spring がカード決済サービスを管理し、外部 API とイベント送信口を渡す
@Service
public record CreditService(CreditApi creditApi, QueryGateway queryGateway, EventGateway eventGateway) {
    // ▶ @CommandHandler：Axon が ExecuteCreditPaymentCommand を受け、集約の外でこのメソッドを呼ぶ
    @CommandHandler
    public void handle(ExecuteCreditPaymentCommand command) {
        var response = creditApi.makePayment(new CreditMakePaymentRequest(
            command.paymentProcessId(), command.accountId(), command.amount()));
        // ▶ 非200なら再試行の判断に使う失敗を公開し、承認・拒否の分岐には進まない
        if (response.statusCode() != 200) {
            eventGateway.publish(new CreditMakePaymentFailedEvent(command, null));
            return;
        }
        if (response.accepted()) {
            eventGateway.publish(new CreditAcceptedEvent(command.paymentProcessId()));
        } else {
            eventGateway.publish(new CreditRejectedEvent(command.paymentProcessId()));
        }
    }
}
