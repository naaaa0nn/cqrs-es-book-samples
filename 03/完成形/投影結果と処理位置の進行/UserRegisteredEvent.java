package org.example.cqrsesbooksamples.chapter03._63;

// ▶ ユーザが登録された事実。購読側の保存結果と処理位置を観察するために流す
public record UserRegisteredEvent(
    String userId,
    String name,
    String email
) {}
