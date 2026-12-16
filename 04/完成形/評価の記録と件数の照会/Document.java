// 紙面照合: 4.2
package org.example.cqrsesbooksamples.chapter04._01;


// ▶ 文書の登録を判断する集約。文書を識別する ID を状態に残す
public record Document(String documentId) {
    // ▶ タイトルも本文も空でない場合にだけ、登録を表す事実を作る
    public static DocumentCreatedEvent create(String documentId, String title, String content) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Content is required");
        }
        return new DocumentCreatedEvent(documentId, title, content);
    }

    // ▶ 表示に使う本文はイベントに残し、集約は文書 ID で復元する
    public static Document applyEvent(DocumentCreatedEvent event) {
        return new Document(event.documentId());
    }

    public Document applyEvent(DocumentEvent event) {
        return switch (event) {
            case DocumentCreatedEvent e -> applyEvent(e);
            default -> throw new IllegalStateException("Unknown event type: " + event);
        };
    }
}
