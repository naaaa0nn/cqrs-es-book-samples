package org.example.cqrsesbooksamples.chapter04._01;

// ▶ 文書 ID を渡し、本文と集計済みの評価件数の照会を依頼する
public record FindDocumentViewQuery(String documentId) {}
