package org.example.cqrsesbooksamples.chapter04;

import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;

// 本書の標準に合わせ、ストリーミング型の既定をPooledStreamingEventProcessorにする
// ▶ イベント処理全体に処理方式と例外の伝え方の既定値を設ける
// ▶ @AutoConfiguration：イベント処理の既定値を設定する Spring Boot の自動構成。起動時に読み込まれる
@AutoConfiguration
public class PooledProcessorDefaultConfig {
    // ▶ @Autowired：Spring が初期化時に EventProcessingConfigurer を渡し、このメソッドを呼ぶ
    @Autowired
    public void configure(EventProcessingConfigurer configurer) {
        configurer.usingPooledStreamingEventProcessors();
        // ハンドラ例外は握りつぶさず伝播させ、同じ位置から再試行する（第3章で示したエラーハンドラ登録と同じ方針）
        configurer.registerDefaultListenerInvocationErrorHandler(conf -> PropagatingErrorHandler.instance());
    }
}
