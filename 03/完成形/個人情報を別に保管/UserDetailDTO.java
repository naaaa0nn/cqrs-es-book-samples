package org.example.cqrsesbooksamples.chapter03._33;

import java.time.Instant;

// ▶ 表示名と登録情報に、参照先から取得できた個人情報を添えて返す詳細
public record UserDetailDTO(
    String userId,
    String displayName,
    String email,
    String phoneNumber,
    String address,
    Instant createdAt
) {}
