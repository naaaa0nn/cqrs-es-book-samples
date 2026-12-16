package org.example.cqrsesbooksamples.chapter03._33;

// ▶ メール・電話番号・住所の暗号文を、別保管先への書き込みに渡す
public record EncryptedPersonalInformation(
    String email,
    String phoneNumber,
    String address
) {}
