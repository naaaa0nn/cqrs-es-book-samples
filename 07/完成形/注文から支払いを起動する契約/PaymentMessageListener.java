// 紙面照合: 7.17
package org.example.cqrsesbooksamples.chapter07._20;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


// 決済システムの実装
// ▶ 注文側の Kafka メッセージを、決済処理の入口で受け取る
// ▶ @Component：Spring が支払い依頼の受信先を管理する
@Component
public class PaymentMessageListener {
    // ▶ @KafkaListener：Spring が payment-requests を購読し、受け取るたびにこの処理を呼ぶ
    @KafkaListener(topics = "payment-requests")
    public void handlePaymentRequest(PaymentRequestMessage message) {
        // 支払い処理の実行
    }
}
