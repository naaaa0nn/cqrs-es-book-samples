package org.example.cqrsesbooksamples.chapter10._09;

import org.axonframework.config.EventProcessingConfiguration;
import org.axonframework.eventhandling.StreamingEventProcessor;
import org.springframework.stereotype.Component;

// ▶ 名前で指定した投影プロセッサのイベント処理担当を分割・統合する
// ▶ @Component：Spring が Axon のプロセッサを操作する部品を管理する
@Component
public class ProcessorSegmentController {
    private final EventProcessingConfiguration eventProcessingConfiguration;

    public ProcessorSegmentController(EventProcessingConfiguration eventProcessingConfiguration) {
        this.eventProcessingConfiguration = eventProcessingConfiguration;
    }

    // ▶ 指定セグメントを二つに分け、担当を並行に処理できるようにする
    public void splitSegment(String processorName, int segmentId) {
        StreamingEventProcessor processor = eventProcessingConfiguration
            .eventProcessor(processorName, StreamingEventProcessor.class)
            .orElseThrow(() -> new IllegalArgumentException("Processor not found"));

        // ▶ 分割の完了を待ち、実行できなかった場合は呼び出し側へ失敗を返す
        boolean succeeded = processor.splitSegment(segmentId).join();
        if (!succeeded) {
            throw new IllegalStateException(
                "Failed to split segment " + segmentId + " of " + processorName);
        }
    }

    // ▶ 指定セグメントを対応する相手とまとめ、処理担当を減らす
    public void mergeSegment(String processorName, int segmentId) {
        StreamingEventProcessor processor = eventProcessingConfiguration
            .eventProcessor(processorName, StreamingEventProcessor.class)
            .orElseThrow(() -> new IllegalArgumentException("Processor not found"));

        // ▶ 統合の完了を待ち、実行できなかった場合は呼び出し側へ失敗を返す
        boolean succeeded = processor.mergeSegment(segmentId).join();
        if (!succeeded) {
            throw new IllegalStateException(
                "Failed to merge segment " + segmentId + " of " + processorName);
        }
    }
}
