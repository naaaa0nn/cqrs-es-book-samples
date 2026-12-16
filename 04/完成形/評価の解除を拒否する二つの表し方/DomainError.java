package org.example.cqrsesbooksamples.chapter04._11;

// ▶ 結果型で返す業務上の拒否が、理由を呼び手へ伝えるための契約
public interface DomainError {
    String message();
}
