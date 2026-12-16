package org.example.cqrsesbooksamples.chapter07.support;

import java.util.UUID;

// ▶ 支払いを依頼する口座の UUID を、口座専用の識別子として扱う
public record AccountId(UUID value) {
}
