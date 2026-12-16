package org.example.cqrsesbooksamples.chapter03._45;

// ▶ 購読する区画の操作を試すための、ID と名前を持つユーザ登録の事実
public record UserRegisteredEvent(
    String userId,
    String name
) {}
