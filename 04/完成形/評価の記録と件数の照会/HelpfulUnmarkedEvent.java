package org.example.cqrsesbooksamples.chapter04._01;

// ▶ 一人分の評価を解除した事実。文書 ID で集計先を見分けられる
public record HelpfulUnmarkedEvent(String documentId, String userId) implements HelpfulEvent {}
