package org.example.cqrsesbooksamples.chapter10._11;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 文書 ID ごとに「参考になった」の件数を保持する読み取り用の行
// ▶ @Entity：JPA が文書ごとの件数を永続化する
@Entity
// ▶ @Table：JPA が文書の件数を対応付ける表を document_views に指定する
@Table(name = "document_views")
public class DocumentView {
    // ▶ @Id：JPA が documentId を文書の照会行の主キーとして使う
    @Id
    private String documentId;
    private int helpfulCount;

    // ▶ JPA が文書の照会行を読み戻すとき、まず空の行オブジェクトを作るために使う
    protected DocumentView() {
    }

    public DocumentView(String documentId, int helpfulCount) {
        this.documentId = documentId;
        this.helpfulCount = helpfulCount;
    }

    public String getDocumentId() {
        return documentId;
    }

    public int getHelpfulCount() {
        return helpfulCount;
    }
}
