package org.example.cqrsesbooksamples.chapter07._01;

// ▶ 支払い照会で返す進捗。受付から承認・振込依頼・完了を区別する
public enum PaymentProcessState {
    STARTED,
    CREDIT_ACCEPTED,
    BANK_TRANSFER_REQUESTED,
    COMPLETED
}
