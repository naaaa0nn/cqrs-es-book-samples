// 紙面照合: 10.6
package org.example.cqrsesbooksamples.chapter10._11;

import org.axonframework.config.Configuration;
import org.axonframework.config.EventProcessingConfigurer;
import org.springframework.beans.factory.annotation.Autowired;


// ▶ イベントストアを読む document-view のプロセッサとまとめ書きの単位を設定する
// ▶ @org.springframework.context.annotation.Configuration：Spring が文書投影の設定クラスとして扱う
@org.springframework.context.annotation.Configuration
public class AxonConfig {
    // ▶ @Autowired：Spring が Axon の設定部品を渡し、文書プロセッサを登録する
    @Autowired
    public void configure(EventProcessingConfigurer configurer) {
        configurer.registerPooledStreamingEventProcessor(
            "document-view",
            Configuration::eventStore,
            (config, builder) -> builder
                .batchSize(100)          // 1トランザクションで処理するイベントのバッチサイズ
                .initialSegmentCount(1)  // 例を単一セグメントで動かすための指定
        );
    }
}
