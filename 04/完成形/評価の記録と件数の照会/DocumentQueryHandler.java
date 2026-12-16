// 紙面照合: 4.18
package org.example.cqrsesbooksamples.chapter04._01;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;


// ▶ 文書 ID に対応する表示内容と評価件数を、照会用の表から読み出す
// ▶ @Component：Spring が文書の照会ハンドラを管理し、Axon が検出できる
@Component
public class DocumentQueryHandler {
    private final DocumentViewRepository repository;

    public DocumentQueryHandler(DocumentViewRepository repository) {
        this.repository = repository;
    }

    // ▶ @QueryHandler：Axon が FindDocumentViewQuery を受けると呼び、文書の照会行を返す
    @QueryHandler
    public DocumentView handle(FindDocumentViewQuery query) {
        return repository.findById(query.documentId())
            .orElseThrow();
    }
}
