package org.example.cqrsesbooksamples.chapter04._37;

// ▶ 登録・完了・失敗の事実を、同じ送金の履歴として扱うための契約
public interface TransferEvent {
    TransferId transferId();
}
