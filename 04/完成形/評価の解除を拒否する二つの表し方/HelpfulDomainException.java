// 紙面照合: 4.9
package org.example.cqrsesbooksamples.chapter04._09;

import org.example.cqrsesbooksamples.chapter04._01.HelpfulId;


// ▶ 評価の業務例外を、この型に属する二つの拒否理由に限定する
public sealed class HelpfulDomainException extends RuntimeException {
    private HelpfulDomainException(String message) {
        super(message);
    }

    // ▶ すでに解除済みの評価を再び解除しようとしたことを伝える
    public static final class AlreadyUnmarkedException extends HelpfulDomainException {
        public AlreadyUnmarkedException(HelpfulId id) {
            super("Helpful is already unmarked: " + id);
        }
    }

    // ▶ 評価を操作できない状態を、呼び手が理由つきで受け取るための型
    public static final class InvalidStateException extends HelpfulDomainException {
        public InvalidStateException(String message) {
            super(message);
        }
    }
}
