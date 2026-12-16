package org.example.cqrsesbooksamples.chapter08;

import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;

// 本書の標準に合わせ、ストリーミング型の既定をPooledStreamingEventProcessorにする
// ▶ 注文のポリシーや投影がイベントを読み進めるための既定設定
// ▶ @AutoConfiguration：Spring Boot が起動時に読み込む注文イベント処理の自動構成を示す
@AutoConfiguration
public class PooledProcessorDefaultConfig {
    // ▶ @Autowired：Spring が EventProcessingConfigurer を渡し、注文のイベント処理の既定を設定する
    @Autowired
    public void configure(EventProcessingConfigurer configurer) {
        configurer.usingPooledStreamingEventProcessors();
        // ハンドラ例外は握りつぶさず伝播させ、同じ位置から再試行する（第3章で示したエラーハンドラ登録と同じ方針）
        configurer.registerDefaultListenerInvocationErrorHandler(conf -> PropagatingErrorHandler.instance());
    }
}
