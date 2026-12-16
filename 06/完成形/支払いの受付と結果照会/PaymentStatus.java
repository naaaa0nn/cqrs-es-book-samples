package org.example.cqrsesbooksamples.chapter06._24;

// ▶ 照会側の状態。受付後の待機・決済完了・カード拒否を表示に使う
public enum PaymentStatus {
    PENDING,
    COMPLETED,
    FAILED;

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isFailed() {
        return this == FAILED;
    }
}
