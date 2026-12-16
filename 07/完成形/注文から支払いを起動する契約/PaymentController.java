// 紙面照合: 7.16
package org.example.cqrsesbooksamples.chapter07._19;

import java.util.UUID;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ▶ 決済側が定めた支払い依頼の形式を HTTP で受け付ける入口
// ▶ @RestController：Spring MVC が決済依頼を受け付け、応答を HTTP の本文に書くクラスにする
@RestController
// ▶ @RequestMapping：決済側の受付 URL を /api/payments にする
@RequestMapping("/api/payments")
public class PaymentController {
    // ▶ @PostMapping：POST /api/payments を決済受付に振り分ける
    @PostMapping
    // ▶ @RequestBody：HTTP の本文を PaymentRequest に変換する
    public PaymentResponse createPayment(@RequestBody PaymentRequest request) {
        // 支払い処理の実行
        // ▶ この例の応答は、新しい支払い ID と受付状態を返す
        return new PaymentResponse(UUID.randomUUID().toString(), "ACCEPTED");
    }
}
