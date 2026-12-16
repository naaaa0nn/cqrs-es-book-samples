package org.example.cqrsesbooksamples.chapter04._01;

// ▶ 新しい文書を登録するため、タイトルと本文を集約の作成処理へ渡す
public record CreateDocumentCommand(
    String title,
    String content
) {}
