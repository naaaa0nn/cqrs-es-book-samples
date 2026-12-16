package org.example.cqrsesbooksamples.chapter04._29;

// ▶ 注文が在庫確保の結果待ちか、確定または取消に至ったかを示す
public enum OrderStatus {
    PENDING,
    COMPLETED,
    CANCELLED
}
