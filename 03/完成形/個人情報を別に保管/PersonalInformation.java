package org.example.cqrsesbooksamples.chapter03._33;

// ▶ ユーザの履歴と別に保管する個人情報。保存側と照会側が平文で扱う
public record PersonalInformation(
    String email,
    String phoneNumber,
    String address
) {}
