// 紙面照合: 6.8
package org.example.cqrsesbooksamples.chapter06._09;

import java.time.Duration;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.example.cqrsesbooksamples.chapter06._01.CreditAcceptedEvent;
import org.example.cqrsesbooksamples.chapter06._01.CreditApi;
import org.example.cqrsesbooksamples.chapter06._01.ExecuteCreditPaymentCommand;
import org.example.cqrsesbooksamples.chapter06._01.CreditMakePaymentFailedEvent;
import org.example.cqrsesbooksamples.chapter06._01.CreditMakePaymentRequest;
import org.example.cqrsesbooksamples.chapter06._01.CreditMakePaymentResponse;
import org.example.cqrsesbooksamples.chapter06._01.CreditRejectedEvent;
import org.springframework.stereotype.Service;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.vavr.control.Try;


// ▶ 一件のカード決済依頼の処理中に再試行し、最後の結果をイベントで知らせる
// ▶ @Service：Spring がカード決済サービスを管理し、API などの依存を渡す
@Service
public class CreditService {

    private final CreditApi creditApi;
    private final QueryGateway queryGateway;
    private final EventGateway eventGateway;
    private final Retry retry;

    public CreditService(CreditApi creditApi, QueryGateway queryGateway, EventGateway eventGateway) {
        this.creditApi = creditApi;
        this.queryGateway = queryGateway;
        this.eventGateway = eventGateway;

        // ▶ 初回を含め最大3回試行し、次に試すまでこの呼び出しの中で5秒待つ
        this.retry = Retry.of("creditRetry", RetryConfig.<CreditMakePaymentResponse>custom()
            .maxAttempts(3)
            .waitDuration(Duration.ofSeconds(5))
            .retryOnResult(response -> response.statusCode() != 200)  // 非200応答も再試行の対象にする
            .build());
    }

    // ▶ @CommandHandler：Axon が ExecuteCreditPaymentCommand を受け、再試行付きの決済処理を呼ぶ
    @CommandHandler
    public void handle(ExecuteCreditPaymentCommand command) {
        var result = Try.of(() -> Retry.decorateSupplier(retry,
            () -> creditApi.makePayment(new CreditMakePaymentRequest(
                command.paymentProcessId(), command.accountId(), command.amount()))
        ).get());

        if (result.isFailure()) {
            // 接続エラー等で再試行を使い切った場合も失敗イベントを発行する
            eventGateway.publish(new CreditMakePaymentFailedEvent(command, result.getCause().getMessage()));
            return;
        }

        var response = result.get();
        if (response.statusCode() != 200) {
            // 再試行を使い切ってもHTTPが失敗のままなら、基本パターンと同じ扱いで失敗イベントを発行する
            eventGateway.publish(new CreditMakePaymentFailedEvent(command, "HTTP " + response.statusCode()));
            return;
        }

        // ▶ HTTP 200 まで届いた結果を、決済の承認と業務上の拒否に分けて公開する
        if (response.accepted()) {
            eventGateway.publish(new CreditAcceptedEvent(command.paymentProcessId()));
        } else {
            eventGateway.publish(new CreditRejectedEvent(command.paymentProcessId()));
        }
    }
}
