// 紙面照合: 3.12
package org.example.cqrsesbooksamples.chapter03._45;

import java.util.concurrent.CompletableFuture;

import org.axonframework.config.EventProcessingConfiguration;
import org.axonframework.eventhandling.StreamingEventProcessor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ▶ 管理者からの HTTP 操作を、購読処理を担当するプロセッサに渡す
// ▶ @RestController：Spring MVC がセグメント操作を受け、結果を HTTP 応答にする
@RestController
// ▶ @RequestMapping：分割・統合・解放を /admin/segments 配下で受ける
@RequestMapping("/admin/segments")
public class SegmentManagementController {
    private final EventProcessingConfiguration config;

    public SegmentManagementController(EventProcessingConfiguration config) {
        this.config = config;
    }

    // ▶ @PostMapping：指定されたセグメントを分割する POST を受ける
    @PostMapping("/{processingGroup}/split/{segmentId}")
    public CompletableFuture<ResponseEntity<String>> splitSegment(
            // ▶ @PathVariable：Spring MVC が URL の processingGroup を引数に渡す。分割先の検索に使う
            @PathVariable String processingGroup,
            // ▶ @PathVariable：Spring MVC が URL の segmentId を分割対象の引数に渡す
            @PathVariable int segmentId) {

        // ▶ 対象が無ければ404。見つかれば分割の結果を待って200か500を返す
        return config.eventProcessor(processingGroup, StreamingEventProcessor.class)
            .map(processor -> processor.splitSegment(segmentId)
                .thenApply(success ->
                    success
                        ? ResponseEntity.ok("Segment " + segmentId + " has been split")
                        : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Failed to split segment " + segmentId)
                ))
            .orElse(CompletableFuture.completedFuture(
                ResponseEntity.notFound().build()
            ));
    }

    // ▶ @PostMapping：指定されたセグメントを統合する POST を受ける
    @PostMapping("/{processingGroup}/merge/{segmentId}")
    public CompletableFuture<ResponseEntity<String>> mergeSegment(
            // ▶ @PathVariable：Spring MVC が URL の processingGroup を引数に渡す。統合先の検索に使う
            @PathVariable String processingGroup,
            // ▶ @PathVariable：Spring MVC が URL の segmentId を統合対象の引数に渡す
            @PathVariable int segmentId) {

        // ▶ 統合の成否は Future で受け、完了時に HTTP の結果へ変換する
        return config.eventProcessor(processingGroup, StreamingEventProcessor.class)
            .map(processor -> processor.mergeSegment(segmentId)
                .thenApply(success ->
                    success
                        ? ResponseEntity.ok("Segment " + segmentId + " has been merged")
                        : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Failed to merge segment " + segmentId)
                ))
            .orElse(CompletableFuture.completedFuture(
                ResponseEntity.notFound().build()
            ));
    }

    // ▶ @PostMapping：指定されたセグメントの担当を解放する POST を受ける
    @PostMapping("/{processingGroup}/release/{segmentId}")
    public ResponseEntity<String> releaseSegment(
            // ▶ @PathVariable：Spring MVC が URL の processingGroup を引数に渡す。解放先の検索に使う
            @PathVariable String processingGroup,
            // ▶ @PathVariable：Spring MVC が URL の segmentId を解放対象の引数に渡す
            @PathVariable int segmentId) {
        return config.eventProcessor(processingGroup, StreamingEventProcessor.class)
            .map(processor -> {
                // ▶ 現プロセッサに担当の解放を依頼し、別の実行インスタンスが取得できるようにする
                processor.releaseSegment(segmentId);
                return ResponseEntity.ok("Segment " + segmentId + " has been released");
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
