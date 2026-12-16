package org.example.cqrsesbooksamples.chapter03._35;

// ▶ 登録時に集約へ渡す氏名とメール。履歴に載せる前に暗号化する
public record PersonalData(
    String name,
    String email
) {}
