// 紙面照合: 7.4
package org.example.cqrsesbooksamples.chapter07._05;

import java.util.UUID;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.MetaData;
import org.axonframework.queryhandling.QueryGateway;
import org.example.cqrsesbooksamples.chapter07.support.GetAccountQuery;
import org.example.cqrsesbooksamples.chapter07.support.GetAccountQueryResult;
import org.example.cqrsesbooksamples.chapter07.support.NotFoundException;
import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;
import org.example.cqrsesbooksamples.chapter07.support.PaymentsPostRequest;
import org.example.cqrsesbooksamples.chapter07.support.PaymentsPostResponse;
import org.example.cqrsesbooksamples.chapter07.support.StartPaymentCommand;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;


// ▶ HTTP で支払いを受け付け、口座を確認して追跡用の ID を返す
// ▶ @Tag：OpenAPI の文書に Payment API のグループを作る
@Tag(description = "Payment API", name = "Payment API")
// ▶ @RestController：Spring MVC が支払いを受け付け、結果を HTTP の本文に書くクラスにする
@RestController
// ▶ @RequestMapping：支払い受付の共通 URL を /api/payments にする
@RequestMapping("/api/payments")
public record PaymentsController(CommandGateway commandGateway, QueryGateway queryGateway) {
    // ▶ @Operation：OpenAPI に支払い依頼の操作の概要を指定する
    @Operation(summary = "Request payment.")
    // ▶ @PostMapping：POST /api/payments を支払い受付に振り分ける
    @PostMapping
    // ▶ @ResponseStatus：受付が正常に戻れば HTTP 201 を返す
    @ResponseStatus(HttpStatus.CREATED)
    // ▶ @RequestBody：HTTP の本文を PaymentsPostRequest に変換する
    public PaymentsPostResponse post(@RequestBody PaymentsPostRequest request) {
        var query = new GetAccountQuery(request.accountId());
        // ▶ 口座照会の結果を待ち、存在する口座だけを支払い受付に進める
        var getAccountResult = queryGateway.query(query, GetAccountQueryResult.class).join();
        if (getAccountResult.accountData().isEmpty()) {
            throw new NotFoundException("Account not found");
        }
        // 独自のプロセスIDを採番し、コマンドとメタデータの両方に載せる
        var processId = UUID.randomUUID();
        var metadata = MetaData.with("processId", processId.toString());
        // ▶ 受付コマンドの結果まで待つ。追跡の投影反映は待たない
        commandGateway.sendAndWait(
            new StartPaymentCommand(processId, request.accountId(), request.amount(), request.paymentMethod()),
            metadata);
        return new PaymentsPostResponse(processId.toString());
    }
}
