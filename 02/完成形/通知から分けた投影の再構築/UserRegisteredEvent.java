package org.example.cqrsesbooksamples.chapter02._76;

// ▶ 登録された事実を伝え、照会の再構築と歓迎メールの宛先決定に使う
public record UserRegisteredEvent(
    String userId,
    String name,
    String email
) {}
