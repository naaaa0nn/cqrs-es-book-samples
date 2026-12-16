// 紙面照合: 3.10
package org.example.cqrsesbooksamples.chapter03._41;

import org.axonframework.config.EventProcessingConfiguration;
import java.util.Collections;

import org.axonframework.eventhandling.GapAwareTrackingToken;
import org.axonframework.eventhandling.StreamingEventProcessor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


// ▶ 管理者が指定した位置から、購読プロセッサに履歴を読み直させる
// ▶ @RestController：Spring MVC が再生の指示を受け、操作結果を HTTP で返す
@RestController
// ▶ @RequestMapping：再生を依頼する管理用 URL を /admin 配下に置く
@RequestMapping("/admin")
public class ProjectionAdminController {
    private final EventProcessingConfiguration config;

    public ProjectionAdminController(EventProcessingConfiguration config) {
        this.config = config;
    }

    // ▶ @PostMapping：指定のプロセッサを指定位置から再生する POST を受ける
    @PostMapping("/reset/{processingGroup}/to-position")
    public ResponseEntity<String> resetProcessorToPosition(
            // ▶ @PathVariable：Spring MVC が URL の processingGroup を引数に渡す。再生先の検索に使う
            @PathVariable String processingGroup,
            // ▶ @RequestParam：クエリの position をリセット先の処理位置として受け取る
            @RequestParam long position) {
        return config.eventProcessor(processingGroup, StreamingEventProcessor.class)
            .map(processor -> {
                // ▶ プロセッサを停止して処理位置を置き直し、再起動で後続を読み始める
                processor.shutDown();
                processor.resetTokens(streamableMessageSource ->
                    GapAwareTrackingToken.newInstance(position, Collections.emptyList()));
                processor.start();
                // ▶ 応答は再生の起動を示す。履歴を読み終わるまで待つ処理はここに無い
                return ResponseEntity.ok("Processor " + processingGroup +
                    " has been reset to position " + position);
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
