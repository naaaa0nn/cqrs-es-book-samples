package org.example.cqrsesbooksamples.chapter03._68;

import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ▶ 登録イベントを失敗後に再試行するテスト用の起動設定
// ▶ @SpringBootApplication：Spring Boot の起動設定にし、再試行テスト用の投影を探索する
@SpringBootApplication
public class Chapter03_68TestApplication {
    // 失敗を握りつぶさず伝播させ、トランザクションごとロールバックさせる
    // ▶ @Autowired：Spring が Axon の設定器を渡し、起動時にエラー処理を登録する
    @Autowired
    public void configure(EventProcessingConfigurer configurer) {
        configurer.registerListenerInvocationErrorHandler(
            "retry-projection", conf -> PropagatingErrorHandler.instance());
    }
}
