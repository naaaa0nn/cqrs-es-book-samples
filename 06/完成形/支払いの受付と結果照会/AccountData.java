package org.example.cqrsesbooksamples.chapter06._01;

import java.util.UUID;

// ▶ 口座の照会側が保持する識別子と表示名
public record AccountData(UUID accountId, String name) {}
