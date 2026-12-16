package org.example.cqrsesbooksamples.chapter03._35;

// ▶ ユーザ ID と鍵参照を指定し、入力の個人情報を暗号化して登録するよう依頼する
public record RegisterUserCommand(
    String userId,
    String keyReference,
    PersonalData personalData
) {}
