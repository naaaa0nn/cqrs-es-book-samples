package org.example.cqrsesbooksamples.chapter03._04;

// ▶ どちらの版を使っても同じ形で返す要約。ユーザ ID と表示名だけを持つ
public record UserSummary(String userId, String displayName) {}
