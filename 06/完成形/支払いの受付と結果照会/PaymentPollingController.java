// 紙面照合: 6.20
package org.example.cqrsesbooksamples.chapter06._24;

import java.time.Duration;
import java.util.UUID;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.example.cqrsesbooksamples.chapter06._01.StartPaymentCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;


// ▶ 支払いを開始して状態照会を繰り返し、終端状態を同じ HTTP 応答で返す
// ▶ @Tag：繰り返し照会で結果を待つ API を、OpenAPI 文書で Payment API に分類する
@Tag(description = "Payment API", name = "Payment API")
// ▶ @RestController：Spring MVC の支払い照会として登録し、繰り返し照会の結果を応答本文にする
@RestController
// ▶ @RequestMapping：繰り返し照会で結果を待つコントローラの共通パスを /api/payments にする
@RequestMapping("/api/payments")
public record PaymentPollingController(
    CommandGateway commandGateway,
    QueryGateway queryGateway
) {
    private static final Logger logger = LoggerFactory.getLogger(PaymentPollingController.class);

    // ▶ @Operation：OpenAPI の操作概要に、繰り返し照会で支払い結果を待つと記す
    @Operation(summary = "Request payment with sync response (polling-based).")
    // ▶ @PostMapping：Spring MVC が POST /api/payments/sync-polling でこの照会処理を呼ぶ
    @PostMapping("/sync-polling")
    // ▶ @RequestBody：HTTP 本文の口座・金額・手段を PaymentRequest に変換する
    public Mono<PaymentResult> requestPaymentSyncPolling(@RequestBody PaymentRequest request) {
        var processId = UUID.randomUUID();
        logger.info("Payment Process ID (polling): {}", processId);

        return Mono.fromFuture(() -> commandGateway.send(new StartPaymentCommand(
                processId, request.accountId(), request.amount(), request.method())))
            // ▶ 開始コマンドの結果を受けてから、同じ支払い ID の投影を照会する
            .then(Mono.fromFuture(() -> queryGateway.query(
                    new PaymentStatusQuery(processId),
                    ResponseTypes.instanceOf(PaymentStatus.class)))
                .map(status -> {
                    if (status.isCompleted() || status.isFailed()) {
                        return new PaymentResult(processId, status);
                    }
                    throw new IllegalStateException("not yet");
                })
                // ▶ 未確定や照会エラーで照会側を500ms後に再試行する。開始コマンドは送り直さない
                .retryWhen(Retry.fixedDelay(60, Duration.ofMillis(500)))
                // ▶ 照会と再試行に使う待ち時間を全体で30秒に区切る
                .timeout(Duration.ofSeconds(30)));
    }
}
