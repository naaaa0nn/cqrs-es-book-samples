package org.example.cqrsesbooksamples.chapter03._41;

// ▶ 再生の観察で使う登録の事実。投影に届いたユーザを ID で識別する
public record UserRegisteredEvent(
    String userId,
    String name
) {}
