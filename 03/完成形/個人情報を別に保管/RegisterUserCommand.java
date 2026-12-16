package org.example.cqrsesbooksamples.chapter03._33;

// ▶ 履歴へユーザ ID・表示名・個人情報の参照 ID を残す登録の指示
public record RegisterUserCommand(
    String userId,
    String personalInfoId,
    String displayName
) {}
