package org.example.cqrsesbooksamples.chapter07.support;

import java.util.UUID;

// ▶ 支払い受付前の照会で見つかった口座の ID と名前を持つ
public record AccountData(UUID accountId, String name) {}
