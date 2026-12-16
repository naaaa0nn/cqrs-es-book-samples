package org.example.cqrsesbooksamples.chapter02._2;

// ▶ 更新で受け入れた名前とメールを購読側に伝える。null は変更なしを表す
public record UserUpdatedEvent(
    String userId,
    String name,
    String email
) implements UserEvent {
}
