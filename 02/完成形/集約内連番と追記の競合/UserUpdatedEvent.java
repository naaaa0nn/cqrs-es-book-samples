package org.example.cqrsesbooksamples.chapter02._17;

// ▶ 更新した名前とメールを既存ユーザの履歴に記録する事実
public record UserUpdatedEvent(String userId, String name, String email) {}
