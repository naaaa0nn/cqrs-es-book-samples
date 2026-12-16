package org.example.cqrsesbooksamples.chapter03._33;

import java.time.Instant;
import java.util.List;

// ▶ 取得できた個人情報とユーザの履歴をまとめて返すエクスポートの応答
public record UserDataExport(
    String userId,
    PersonalInformation personalInformation,
    List<Object> events,
    Instant exportedAt
) {}
