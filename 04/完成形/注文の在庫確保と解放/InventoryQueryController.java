package org.example.cqrsesbooksamples.chapter04._20;

import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 削除済み（旧 4.26）
// ▶ 商品の表示用在庫を照会し、結果を HTTP で返す
// ▶ @RestController：この照会を Spring MVC の窓口に登録し、戻り値を応答本文にする
@RestController
// ▶ @RequestMapping：この照会 API の共通パスを /inventory にする
@RequestMapping("/inventory")
public class InventoryQueryController {
    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    // ▶ @GetMapping：Spring MVC が GET /inventory/{productId} でこのメソッドを呼ぶ
    @GetMapping("/{productId}")
    // ▶ @PathVariable：Spring MVC が URL の productId を、この照会メソッドの引数に渡す
    public ProductInventoryResponse getInventory(@PathVariable String productId) {
        var query = new GetProductInventoryQuery(productId);
        // ▶ 照会ハンドラの応答を待ってから、商品情報と数量を返す
        var result = queryGateway.query(query, ProductInventoryQueryResult.class).join();
        return new ProductInventoryResponse(
            result.name(),
            result.price(),
            result.quantity()
        );
    }
}
