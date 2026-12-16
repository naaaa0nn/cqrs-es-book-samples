// 紙面照合: 4.8
package org.example.cqrsesbooksamples.chapter04._01;


// ▶ 文書と利用者の組ごとに評価済みかを覚え、次に起こす事実を選ぶ
public record Helpful(HelpfulId id, boolean marked) {
    public static HelpfulMarkedEvent create(HelpfulId id) {
        return new HelpfulMarkedEvent(id.documentId(), id.userId());
    }

    // ▶ 評価操作の繰り返しで、登録と解除を現在の状態に応じて切り替える
    public HelpfulEvent toggleHelpful(HelpfulId id) {
        return marked
            ? new HelpfulUnmarkedEvent(id.documentId(), id.userId())
            : new HelpfulMarkedEvent(id.documentId(), id.userId());
    }

    // ▶ 明示的な解除では、すでに解除済みの場合に例外で拒む
    public HelpfulUnmarkedEvent unmark() {
        if (!marked) {
            throw new IllegalStateException("Already unmarked");
        }
        return new HelpfulUnmarkedEvent(id.documentId(), id.userId());
    }

    public static Helpful applyEvent(HelpfulId id, HelpfulMarkedEvent event) {
        return new Helpful(id, true);
    }

    // ▶ 復元時は評価の判断をやり直さず、履歴どおりに評価状態を作る
    public Helpful applyEvent(HelpfulEvent event) {
        return switch (event) {
            case HelpfulMarkedEvent _ -> new Helpful(id, true);
            case HelpfulUnmarkedEvent _ -> new Helpful(id, false);
            default -> throw new IllegalStateException("Unknown event type: " + event);
        };
    }
}
