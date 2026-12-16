// 紙面照合: 4.6, 4.7
package org.example.cqrsesbooksamples.chapter04._01;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 一人分の評価の判断を Helpful に渡し、投影が購読できる事実を残す
// ▶ @Aggregate：Axon が一組ごとの評価コマンドと履歴を扱う集約として登録する
@Aggregate
public class HelpfulAggregateAdapter {
    // ▶ @AggregateIdentifier：Axon が評価集約を識別する ID に、文書と利用者の組の HelpfulId を使う
    @AggregateIdentifier
    private HelpfulId helpfulId() {
        return helpful == null ? null : helpful.id();
    }
    private Helpful helpful;

    // ▶ Axon が初回評価や履歴からの復元に使う空の集約を作る
    public HelpfulAggregateAdapter() {
    }


    // ▶ @CommandHandler：Axon が MarkAsHelpfulCommand を受け、対象の評価でこのメソッドを呼ぶ
    @CommandHandler
    // ▶ @CreationPolicy：Axon は対象の評価集約がなければ作り、あれば復元して評価の依頼を渡す
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(MarkAsHelpfulCommand command) {
        var helpfulId = new HelpfulId(command.documentId(), command.userId());
        var event = helpful == null
            ? Helpful.create(helpfulId)
            : helpful.toggleHelpful(helpfulId);
        // ▶ ここで評価状態に反映し、コマンド処理のコミットで履歴が確定する
        AggregateLifecycle.apply(event);
    }


    // ▶ @CommandHandler：Axon が UnmarkAsHelpfulCommand を受け、復元した評価でこのメソッドを呼ぶ
    @CommandHandler
    public void handle(UnmarkAsHelpfulCommand command) {
        var event = helpful.unmark();
        AggregateLifecycle.apply(event);
    }

    // ▶ @EventSourcingHandler：Axon が HelpfulEvent の新規適用時と履歴からの復元時に呼び、評価状態を更新する
    @EventSourcingHandler
    public void on(HelpfulEvent event) {
        if (helpful != null) {
            helpful = helpful.applyEvent(event);
        } else {
            if (event instanceof HelpfulMarkedEvent marked) {
                helpful = Helpful.applyEvent(
                    new HelpfulId(marked.documentId(), marked.userId()), marked);
            } else {
                throw new IllegalStateException("Expected HelpfulMarkedEvent");
            }
        }
    }
}
