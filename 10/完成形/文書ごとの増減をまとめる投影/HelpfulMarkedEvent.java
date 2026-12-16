package org.example.cqrsesbooksamples.chapter10._11;

// ▶ 利用者が文書に「参考になった」を付けた事実。件数の増分になる
public record HelpfulMarkedEvent(String documentId, String userId) {}
