package org.example.cqrsesbooksamples.chapter04._01;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 文書に付けた自分の評価を明示的に解除する依頼
public record UnmarkAsHelpfulCommand(String documentId, String userId) {
    // ▶ @TargetAggregateIdentifier：Axon が解除先を探す ID に、文書と利用者の組の HelpfulId を使う
    @TargetAggregateIdentifier
    public HelpfulId helpfulId() {
        return new HelpfulId(documentId, userId);
    }
}
