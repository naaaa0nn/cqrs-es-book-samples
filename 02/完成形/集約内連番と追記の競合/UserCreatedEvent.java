package org.example.cqrsesbooksamples.chapter02._17;

// ▶ ユーザの作成を記録する履歴の最初の事実。集約はここから ID を復元する
public record UserCreatedEvent(String userId, String name, String email) {}
