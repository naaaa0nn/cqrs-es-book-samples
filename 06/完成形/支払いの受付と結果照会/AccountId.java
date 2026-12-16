package org.example.cqrsesbooksamples.chapter06._01;

import java.util.UUID;

// ▶ 決済で指定する口座を UUID で識別する値
public record AccountId(UUID value) {
}
