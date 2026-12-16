// 紙面照合: 3.1
package org.example.cqrsesbooksamples.chapter03._01;

import org.axonframework.eventsourcing.EventCountSnapshotTriggerDefinition;
import org.axonframework.eventsourcing.SnapshotTriggerDefinition;
import org.axonframework.eventsourcing.Snapshotter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


// ▶ 商品の履歴を短く読み戻せるように、スナップショットを依頼する条件を組み立てる
// ▶ @Configuration：Spring が商品用スナップショットの部品定義を読む
@Configuration
public class AxonConfig {
    // ▶ @Bean：Spring が戻り値を、ProductAggregate が使う productSnapshotTrigger として登録する
    @Bean
    public SnapshotTriggerDefinition productSnapshotTrigger(
        Snapshotter snapshotter
    ) {
        // ▶ 作成条件を満たしたときのスナップショット生成は Snapshotter が担う
        return new EventCountSnapshotTriggerDefinition(
            snapshotter,
            100  // 100イベントごとにスナップショット作成
        );
    }
}
