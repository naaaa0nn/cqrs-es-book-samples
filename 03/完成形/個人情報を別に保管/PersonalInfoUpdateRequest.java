package org.example.cqrsesbooksamples.chapter03._33;

// ▶ HTTP の訂正対象として渡す値。null の項目では現在値を保つ
public record PersonalInfoUpdateRequest(
    String email,
    String phoneNumber,
    String address
) {}
