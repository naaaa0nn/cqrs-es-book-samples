// 紙面照合: 4.6
package org.example.cqrsesbooksamples.chapter04._01;

import org.axonframework.modelling.command.TargetAggregateIdentifier;


// ▶ 初回の評価を記録し、既存の評価なら状態を切り替える依頼
public record MarkAsHelpfulCommand(String documentId, String userId) {
    // ▶ @TargetAggregateIdentifier：Axon が評価先を探す ID に、文書と利用者の組の HelpfulId を使う
    @TargetAggregateIdentifier
    public HelpfulId helpfulId() {
        return new HelpfulId(documentId, userId);
    }
}
