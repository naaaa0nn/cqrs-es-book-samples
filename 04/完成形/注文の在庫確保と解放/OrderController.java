// 紙面照合: 4.24
package org.example.cqrsesbooksamples.chapter04._28;

import java.util.concurrent.CompletableFuture;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.example.cqrsesbooksamples.chapter04._27.CreateOrderRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ▶ 注文 API の入口。明細を受け、まず在庫照会を行う依頼を送る
// ▶ @RestController：Spring MVC の注文受付として登録し、依頼結果を応答本文にする
@RestController
// ▶ @RequestMapping：注文 API の共通パスを /orders にする
@RequestMapping("/orders")
public class OrderController {
    private final CommandGateway commandGateway;

    public OrderController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @PostMapping：Spring MVC が POST /orders を受け、このメソッドで注文依頼を扱う
    @PostMapping
    // ▶ @RequestBody：HTTP 本文を明細つきの CreateOrderRequest に変換する
    public CompletableFuture<String> createOrder(@RequestBody CreateOrderRequest request) {
        var command = new CreateOrderRequestCommand(request.orderLines());
        // ▶ この場では待たず、依頼コマンドの結果を受け取れる Future を MVC に返す
        return commandGateway.send(command);
    }
}
