// 紙面照合: 4.17
package org.example.cqrsesbooksamples.chapter04._01;

import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ▶ 一件の文書と評価件数を、投影から照会して HTTP で返す
// ▶ @RestController：Spring MVC の文書照会として登録し、DocumentView を応答本文にする
@RestController
// ▶ @RequestMapping：文書照会の共通パスを /documents にする
@RequestMapping("/documents")
public class DocumentQueryController {
    private final QueryGateway queryGateway;

    public DocumentQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    // ▶ @GetMapping：Spring MVC が GET /documents/{documentId} を受け、このメソッドを呼ぶ
    @GetMapping("/{documentId}")
    // ▶ @PathVariable：Spring MVC が URL の documentId を、この文書照会の引数に渡す
    public DocumentView get(@PathVariable String documentId) {
        var query = new FindDocumentViewQuery(documentId);
        // ▶ FindDocumentViewQuery の応答を待ち、その文書の照会行を返す
        return queryGateway.query(query, DocumentView.class).join();
    }
}
