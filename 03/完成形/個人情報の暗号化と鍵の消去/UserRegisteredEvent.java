package org.example.cqrsesbooksamples.chapter03._35;

// ▶ 登録履歴に残す事実。個人情報は暗号文と復号用の鍵参照で表す
public record UserRegisteredEvent(
    String userId,
    String keyReference,
    String encryptedData
) {}
