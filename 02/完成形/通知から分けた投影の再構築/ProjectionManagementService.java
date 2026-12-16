package org.example.cqrsesbooksamples.chapter02._76;

import org.axonframework.config.EventProcessingConfiguration;
import org.axonframework.eventhandling.StreamingEventProcessor;
import org.springframework.stereotype.Service;

// 削除済み（旧 2.77）
// ▶ ユーザの照会行を履歴から作り直すため、担当プロセッサを再生に入れる
// ▶ @Service：Spring が投影の再構築を依頼できる部品として管理する
@Service
public class ProjectionManagementService {
    private final EventProcessingConfiguration config;

    public ProjectionManagementService(EventProcessingConfiguration config) {
        this.config = config;
    }

    public void resetUserProjection() {
        // user-projectionグループだけをリセット
        // user-notificationグループは影響を受けない
        config.eventProcessorByProcessingGroup("user-projection", StreamingEventProcessor.class)
            .ifPresent(processor -> {
                // ▶ 停止後に処理位置を戻し、再起動で履歴の読み直しを始める
                processor.shutDown();
                processor.resetTokens();
                processor.start();
            });
    }
}
