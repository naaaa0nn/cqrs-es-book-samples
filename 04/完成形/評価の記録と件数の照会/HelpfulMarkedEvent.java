package org.example.cqrsesbooksamples.chapter04._01;

// ▶ 一人分の評価が付いたことを残し、文書単位の件数加算に使う
public record HelpfulMarkedEvent(String documentId, String userId) implements HelpfulEvent {}
