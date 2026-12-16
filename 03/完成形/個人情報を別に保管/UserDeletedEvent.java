package org.example.cqrsesbooksamples.chapter03._33;

// ▶ ユーザの削除を依頼した結果として、履歴に残すユーザ ID
public record UserDeletedEvent(
    String userId
) {}
