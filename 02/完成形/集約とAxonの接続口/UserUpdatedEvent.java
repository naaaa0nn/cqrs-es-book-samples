package org.example.cqrsesbooksamples.chapter02._19;

// ▶ 更新として受け入れた名前とメールを履歴に残せる形にする
public record UserUpdatedEvent(
    String userId,
    String name,
    String email
) implements UserEvent {
}
