// 紙面照合: 4.3
package org.example.cqrsesbooksamples.chapter04._01;


// ▶ 文書作成時のタイトルと本文を残し、照会用の表示の起点になる
public record DocumentCreatedEvent(String documentId, String title, String content) implements DocumentEvent {}
