package org.example.cqrsesbooksamples.chapter04._09;

import org.example.cqrsesbooksamples.chapter04._01.HelpfulId;
import org.example.cqrsesbooksamples.chapter04._01.HelpfulUnmarkedEvent;

// 削除済み（旧 4.10）
// ▶ 文書と利用者の組の評価を扱う。二重解除は専用例外で呼び手に伝える
public record Helpful(HelpfulId id, boolean marked) {
    // ▶ 解除済みなら事実は作らず、成立した場合だけ解除イベントを返す
    public HelpfulUnmarkedEvent unmark() {
        if (!marked) {
            throw new HelpfulDomainException.AlreadyUnmarkedException(id);
        }
        return new HelpfulUnmarkedEvent(id.documentId(), id.userId());
    }
}
