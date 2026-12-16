package org.example.cqrsesbooksamples.chapter08._21;

import org.axonframework.common.jpa.EntityManagerProvider;
import org.axonframework.common.transaction.TransactionManager;
import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.deadletter.jpa.JpaSequencedDeadLetterQueue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

// ▶ 注文投影が処理できなかったイベントを JPA で保管する設定
/**
 * order-projection グループにデッドレターキューを設定する。
 */
// ▶ @Configuration：Spring に注文投影のエラー処理を組み立てる設定クラスだと示す
@Configuration
public class AxonConfig {
    // ▶ @Autowired：Spring が Axon の設定部品を渡してキューを組み込む
    @Autowired
    public void configureEventProcessing(EventProcessingConfigurer configurer) {
        configurer.registerDeadLetterQueue(
            "order-projection",
            conf -> JpaSequencedDeadLetterQueue.builder()
                .processingGroup("order-projection")
                .entityManagerProvider(conf.getComponent(EntityManagerProvider.class))
                .transactionManager(conf.getComponent(TransactionManager.class))
                .serializer(conf.eventSerializer())
                .build()
        );
    }
}
