// 紙面照合: 4.3
package org.example.cqrsesbooksamples.chapter04._01;


// ▶ 文書そのものに起きた事実に、履歴を識別する文書 ID を持たせる
public interface DocumentEvent {
    String documentId();
}
