// 紙面照合: 9.14

package org.example.cqrsesbooksamples.chapter09._01.config;

import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;

// ▶ 予約の投影と進行がイベントを読み進めるための Axon の既定設定
// ▶ @AutoConfiguration：Spring Boot が起動時に読み込む予約イベント処理の自動構成を示す
@AutoConfiguration
public class PooledProcessorDefaultConfig {
    // ▶ @Autowired：Spring が EventProcessingConfigurer を渡し、予約のイベント処理の既定を設定する
    @Autowired
    public void configure(EventProcessingConfigurer configurer) {
        configurer.usingPooledStreamingEventProcessors();
        // ▶ 失敗をプロセッサまで伝え、処理位置を進めず再試行できるようにする
        configurer.registerDefaultListenerInvocationErrorHandler(conf -> PropagatingErrorHandler.instance());
    }
}
