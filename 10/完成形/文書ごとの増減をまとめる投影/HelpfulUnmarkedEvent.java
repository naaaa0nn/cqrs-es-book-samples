package org.example.cqrsesbooksamples.chapter10._11;

// ▶ 利用者が文書の「参考になった」を外した事実。件数の減分になる
public record HelpfulUnmarkedEvent(String documentId, String userId) {}
