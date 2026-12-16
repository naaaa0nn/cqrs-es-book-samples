package org.example.cqrsesbooksamples.chapter04._01;

// ▶ 文書と利用者の組を、評価に起きた事実に共通して持たせる
public interface HelpfulEvent {
    String documentId();

    String userId();
}
