package org.example.cqrsesbooksamples.chapter02._19;

// ▶ 作成が成立した事実。アダプターがこの ID で User の初期状態を作る
public record UserCreatedEvent(
    String userId,
    String name,
    String email
) implements UserEvent {
}
