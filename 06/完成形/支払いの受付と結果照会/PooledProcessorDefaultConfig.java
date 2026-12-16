package org.example.cqrsesbooksamples.chapter06;

import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;

// 本書の標準に合わせ、ストリーミング型の既定をPooledStreamingEventProcessorにする
// ▶ 購読ハンドラを動かす方式と、失敗時に例外を伝える方式の既定値を設ける
// ▶ @AutoConfiguration：購読ハンドラの処理方式を設定する Spring Boot の自動構成。起動時に読み込まれる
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
