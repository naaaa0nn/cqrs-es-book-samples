package org.example.cqrsesbooksamples.chapter10._11;

// ▶ 文書が作られた事実。評価件数をゼロから数える起点になる
public record DocumentCreatedEvent(String documentId) {}
