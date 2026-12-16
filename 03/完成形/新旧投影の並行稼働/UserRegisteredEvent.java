package org.example.cqrsesbooksamples.chapter03._04;

import java.time.Instant;

// ▶ 一つの登録の事実から、新旧両方の表示形式の照会行を作るための材料
public record UserRegisteredEvent(
    String userId,
    String name,
    String fullName,
    String email,
    Instant registeredAt
) {}
