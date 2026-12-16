// 紙面照合: 6.19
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


// ▶ 支払いを始める前に結果を購読し、最初の終端状態を同じ HTTP 応答で返す
// ▶ @Tag：購読で支払い結果を待つ API を、OpenAPI 文書で Payment API に分類する
@Tag(description = "Payment API", name = "Payment API")
// ▶ @RestController：Spring MVC の支払い照会として登録し、購読の結果を応答本文にする
@RestController
// ▶ @RequestMapping：購読で支払い結果を待つコントローラの共通パスを /api/payments にする
@RequestMapping("/api/payments")
public record PaymentController(
   CommandGateway commandGateway,
   QueryGateway queryGateway
) {
   private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

   // ▶ @Operation：OpenAPI の操作概要に、同じ HTTP 応答で支払い結果を返すと記す
   @Operation(summary = "Request payment with sync response.")
   // ▶ @PostMapping：Spring MVC が POST /api/payments/sync を受け、購読で結果を待つ処理を呼ぶ
   @PostMapping("/sync")
   // ▶ @RequestBody：HTTP 本文の口座・金額・手段を PaymentRequest に変換する
   public Mono<PaymentResult> requestPaymentSync(@RequestBody PaymentRequest request) {
       var processId = UUID.randomUUID();
       logger.info("Payment Process ID: {}", processId);

       // 結果を受け取るためのSubscriptionQueryを準備
       var query = new PaymentStatusQuery(processId);
       // ▶ 同じ ID の購読を先に登録し、開始直後に届く更新を取りこぼさないようにする
       var result = queryGateway.subscriptionQuery(
           query,
           ResponseTypes.instanceOf(PaymentStatus.class),
           ResponseTypes.instanceOf(PaymentStatus.class)
       );

       // 支払い処理の開始（同期入口では呼び出し元が採番したプロセスIDを渡す）
       var send = Mono.fromFuture(() -> commandGateway.send(new StartPaymentCommand(
           processId,
           request.accountId(),
           request.amount(),
           request.method()
       )));

       // コマンド送信の完了後、ノンブロッキングに結果を待機
       return send.then(Mono.from(result.updates()
               // ▶ 完了か拒否の最初の通知を待つ。応答・失敗・中断のいずれでも購読を閉じる
               .filter(status -> status.isCompleted() || status.isFailed())
               .next()
               .map(status -> new PaymentResult(processId, status))
               .timeout(Duration.ofSeconds(30))
       )).doFinally(signalType -> result.close());
   }
}
