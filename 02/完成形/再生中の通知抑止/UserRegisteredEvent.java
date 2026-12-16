package org.example.cqrsesbooksamples.chapter02._75;

// ▶ 登録の事実を購読側に渡す。照会行の作成とメール宛先の決定に使う
public record UserRegisteredEvent(
    String userId,
    String name,
    String email
) {}
