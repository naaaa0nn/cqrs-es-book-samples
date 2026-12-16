// 紙面照合: 6.1
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;


// ▶ 口座を照会してから支払いを受け付け、決済結果を待たずに受付 ID を返す
// ▶ @Tag：支払いの受付 API を、OpenAPI 文書で Payment API に分類する
@Tag(description = "Payment API", name = "Payment API")
// ▶ @RestController：Spring MVC の支払い受付として登録し、受付 ID を応答本文にする
@RestController
// ▶ @RequestMapping：支払いを受け付けるコントローラの共通パスを /api/payments にする
@RequestMapping("/api/payments")
public record PaymentsController(CommandGateway commandGateway, QueryGateway queryGateway) {
    // ▶ @Operation：OpenAPI の操作概要に、支払い依頼を受け付けると記す
    @Operation(summary = "Request payment.")
    // ▶ @PostMapping：Spring MVC が POST /api/payments を受け、このメソッドで支払いを受け付ける
    @PostMapping
    // ▶ @ResponseStatus：受付に成功した HTTP 応答を 201 Created にする
    @ResponseStatus(HttpStatus.CREATED)
    // ▶ @RequestBody：HTTP 本文の口座・金額・手段を PaymentsPostRequest に変換する
    public PaymentsPostResponse post(@RequestBody PaymentsPostRequest request) {
        var query = new GetAccountQuery(request.accountId());
        var getAccountResult = queryGateway.query(query, GetAccountQueryResult.class).join();
        // ▶ 口座情報がなければ支払いを開始せず、この入口から 404 を返す
        if (getAccountResult.accountData().isEmpty()) {
            throw new NotFoundException("Account not found");
        }
        // ▶ 開始コマンドの結果として支払い ID を待つ。決済完了や投影の反映は別に進む
        PaymentProcessId paymentProcessId = commandGateway.sendAndWait(new StartPaymentCommand(request.accountId(), request.amount(), request.paymentMethod()));
        return new PaymentsPostResponse(paymentProcessId.value());
    }
}
