// 紙面照合: 7.17
package org.example.cqrsesbooksamples.chapter07._20;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;


// 注文システムの実装
// ▶ 注文の ID と金額を、決済側が読める支払い依頼へ変換する
// ▶ @Service：Spring が注文側の支払い依頼サービスを管理する
@Service
public class OrderService {
    private final KafkaTemplate<String, PaymentRequestMessage> kafkaTemplate;

    public OrderService(KafkaTemplate<String, PaymentRequestMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void requestPayment(Order order) {
        var message = new PaymentRequestMessage(order.getId(), order.getAmount());
        // ▶ 決済側が購読する payment-requests へ送り、送信結果は待たない
        kafkaTemplate.send("payment-requests", message);
    }
}
