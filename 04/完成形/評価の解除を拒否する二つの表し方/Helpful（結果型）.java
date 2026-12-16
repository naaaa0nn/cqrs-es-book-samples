// 紙面照合: 4.10
package org.example.cqrsesbooksamples.chapter04._11;

import org.example.cqrsesbooksamples.chapter04._01.HelpfulId;
import org.example.cqrsesbooksamples.chapter04._01.HelpfulUnmarkedEvent;

import io.vavr.control.Either;


// ▶ 文書と利用者の組の評価を扱い、解除の成否を戻り値で呼び手へ渡す
public record Helpful(HelpfulId id, boolean marked) {
    // ▶ Either の左に業務上の拒否、右に成立時の解除イベントを載せる
    public Either<DomainError, HelpfulUnmarkedEvent> unmark() {
        if (!marked) {
            return Either.left(new AlreadyUnmarkedError(id));
        }
        return Either.right(new HelpfulUnmarkedEvent(id.documentId(), id.userId()));
    }
}
