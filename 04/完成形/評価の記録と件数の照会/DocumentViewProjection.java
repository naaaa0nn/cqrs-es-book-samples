// 紙面照合: 4.13
package org.example.cqrsesbooksamples.chapter04._01;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 文書の登録と一人分の評価の事実を、文書ごとの照会用の行に集約する
// ▶ @Component：Spring が文書の投影を管理し、保存先を注入できるようにする
@Component
public class DocumentViewProjection {
    private final DocumentViewRepository repository;

    public DocumentViewProjection(DocumentViewRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：Axon が DocumentCreatedEvent を配信すると呼ばれ、評価ゼロの文書行を作る
    @EventHandler
    public void on(DocumentCreatedEvent event) {
        var view = new DocumentView(
            event.documentId(),
            event.title(),
            event.content(),
            0
        );
        repository.save(view);
    }

    // ▶ @EventHandler：Axon が HelpfulMarkedEvent を配信すると呼ばれ、文書の評価件数を増やす
    @EventHandler
    public void on(HelpfulMarkedEvent event) {
        int updated = repository.incrementHelpfulCount(event.documentId());
        // ▶ 更新できた行がゼロなら、集計先の文書がないことを処理側に伝える
        if (updated == 0) {
            throw new IllegalStateException("DocumentView not found: " + event.documentId());
        }
    }

    // ▶ @EventHandler：Axon が HelpfulUnmarkedEvent を配信すると呼ばれ、文書の評価件数を減らす
    @EventHandler
    public void on(HelpfulUnmarkedEvent event) {
        int updated = repository.decrementHelpfulCount(event.documentId());
        if (updated == 0) {
            throw new IllegalStateException("DocumentView not found: " + event.documentId());
        }
    }
}
