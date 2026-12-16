// 紙面照合: 4.12
package org.example.cqrsesbooksamples.chapter04._01;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


// ▶ 文書の本文と全利用者の評価件数を、同じ照会結果で返すための行
// ▶ @Entity：JPA の永続化対象に文書の照会行を登録する
@Entity
// ▶ @Table：JPA が照会行を document_views 表に対応付ける
@Table(name = "document_views")
public class DocumentView {
    // ▶ @Id：JPA が文書の照会行を識別する主キーに documentId を使う
    @Id
    private String documentId;
    private String title;
    private String content;
    private int helpfulCount;

    // ▶ JPA が文書の照会行を読み戻すとき、まず空のオブジェクトを作るために使う
    protected DocumentView() {}

    public DocumentView(String documentId, String title, String content, int helpfulCount) {
        this.documentId = documentId;
        this.title = title;
        this.content = content;
        this.helpfulCount = helpfulCount;
    }

    public String getDocumentId() { return documentId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public int getHelpfulCount() { return helpfulCount; }
}
