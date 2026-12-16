package org.example.cqrsesbooksamples.chapter04._11;

import org.example.cqrsesbooksamples.chapter04._01.HelpfulId;

// ▶ 解除済みの評価を再度解除したとき、結果の失敗側で対象 ID を伝える
public record AlreadyUnmarkedError(HelpfulId id) implements DomainError {
    // ▶ @Override：DomainError の message を実装する印。対象の評価 ID を含む理由を返す
    @Override
    public String message() {
        return "Helpful is already unmarked: " + id;
    }
}
