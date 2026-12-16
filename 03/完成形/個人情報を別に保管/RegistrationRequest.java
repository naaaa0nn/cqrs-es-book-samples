package org.example.cqrsesbooksamples.chapter03._33;

// ▶ HTTP の登録入力。表示名は履歴に、連絡先と住所は別保管先に渡す
public record RegistrationRequest(
    String email,
    String phoneNumber,
    String address,
    String displayName
) {}
