// 紙面照合: 4.1
package org.example.cqrsesbooksamples.chapter04._01;

import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 文書作成の依頼を Document に判断させ、作成の事実を履歴につなぐ
// ▶ @Aggregate：Axon が文書作成の受け手と履歴の復元先として登録する
@Aggregate
public class DocumentAggregateAdapter {
    // ▶ @AggregateIdentifier：Axon がこの文書集約を識別する ID に Document の ID を使う
    @AggregateIdentifier
    private String documentId() {
        return document == null ? null : document.documentId();
    }
    private Document document;

    // ▶ Axon が履歴から文書を復元するとき、初めに空の集約を作るために使う
    public DocumentAggregateAdapter() {
    }

    // ▶ @CommandHandler：Axon が CreateDocumentCommand を受け、このコンストラクタで文書を作る
    @CommandHandler
    public DocumentAggregateAdapter(CreateDocumentCommand command) {
        var documentId = UUID.randomUUID().toString();
        var event = Document.create(
            documentId,
            command.title(),
            command.content()
        );
        // ▶ Axon はコンストラクタを抜けた直後に on を呼び、コマンド処理のコミットで作成を記録する
        AggregateLifecycle.apply(event);
    }

    // ▶ @EventSourcingHandler：Axon が DocumentEvent の新規適用時と履歴からの復元時に呼び、文書に反映する
    @EventSourcingHandler
    public void on(DocumentEvent event) {
        if (document != null) {
            document = document.applyEvent(event);
        } else {
            if (event instanceof DocumentCreatedEvent e) {
                document = Document.applyEvent(e);
            } else {
                throw new IllegalStateException("Expected DocumentCreatedEvent");
            }
        }
    }
}
