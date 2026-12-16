// 紙面照合: 10.7
package org.example.cqrsesbooksamples.chapter10._11;

import java.util.LinkedHashMap;
import java.util.Map;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.messaging.unitofwork.CurrentUnitOfWork;
import org.axonframework.messaging.unitofwork.UnitOfWork;
import org.springframework.stereotype.Component;


// ▶ 文書ごとの「参考になった」の件数を、作成・追加・取消の事実から集計する
// ▶ @Component：Spring が文書の件数を集計する投影を管理する
@Component
// ▶ @ProcessingGroup：Axon が文書イベントの購読を document-view の処理グループに加える
@ProcessingGroup("document-view")
public class BatchingDocumentViewProjection {
    private static final String PENDING_COUNTS = "pendingHelpfulCounts";

    private final DocumentViewRepository repository;

    public BatchingDocumentViewProjection(DocumentViewRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：DocumentCreatedEvent を購読し、件数ゼロで文書行を作る
    @EventHandler
    public void on(DocumentCreatedEvent event) {
        repository.save(new DocumentView(event.documentId(), 0));
    }

    // ▶ @EventHandler：HelpfulMarkedEvent を購読し、文書の増分を積む
    @EventHandler
    public void on(HelpfulMarkedEvent event) {
        addPending(event.documentId(), 1);
    }

    // ▶ @EventHandler：HelpfulUnmarkedEvent を購読し、文書の減分を積む
    @EventHandler
    public void on(HelpfulUnmarkedEvent event) {
        addPending(event.documentId(), -1);
    }

    // すぐにUPDATEせず、バッチ内の増減をドキュメントIDごとに積んでおく
    private void addPending(String documentId, int delta) {
        // ▶ 同じバッチ内で文書ごとの増減を共有し、書き出しの処理は一度だけ登録する
        UnitOfWork<?> unitOfWork = CurrentUnitOfWork.get().root();
        Map<String, Integer> pending = unitOfWork.getOrComputeResource(PENDING_COUNTS, key -> {
            var counts = new LinkedHashMap<String, Integer>();
            // コミット直前（トークン更新と同じトランザクション内）にまとめて書き出す
            unitOfWork.onPrepareCommit(u -> flush(counts));
            return counts;
        });
        pending.merge(documentId, delta, Integer::sum);
    }

    // ▶ 文書行がなければバッチを失敗させ、処理位置だけが進むのを防ぐ
    private void flush(Map<String, Integer> pending) {
        pending.forEach((documentId, delta) -> {
            int updated = repository.addToHelpfulCount(documentId, delta);
            if (updated == 0) {
                throw new IllegalStateException("DocumentView not found: " + documentId);
            }
        });
    }
}
