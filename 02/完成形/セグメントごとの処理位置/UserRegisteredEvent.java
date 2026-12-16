package org.example.cqrsesbooksamples.chapter02._63;

// ▶ セグメント処理を試す入力。登録されたユーザの ID・名前・メールを運ぶ
public record UserRegisteredEvent(
    String userId,
    String name,
    String email
) {}
