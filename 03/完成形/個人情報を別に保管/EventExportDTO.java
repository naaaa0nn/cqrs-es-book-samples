package org.example.cqrsesbooksamples.chapter03._33;

import java.time.Instant;

// ▶ 履歴のエクスポートに載せる1件分。発生時刻・型・データをまとめる
public record EventExportDTO(
    Instant timestamp,
    String eventType,
    Object payload
) {}
