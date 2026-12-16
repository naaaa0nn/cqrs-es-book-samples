package org.example.cqrsesbooksamples.chapter02._19;

// ▶ どのユーザを削除したかを残し、集約を削除済みの状態にできるようにする
public record UserDeletedEvent(
    String userId
) implements UserEvent {
}
