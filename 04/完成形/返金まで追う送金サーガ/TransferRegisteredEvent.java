package org.example.cqrsesbooksamples.chapter04._37;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;

// ▶ 送金元・送金先・金額が決まった事実。サーガの引き落とし依頼の起点になる
public record TransferRegisteredEvent(
    TransferId transferId,
    AccountId sourceAccountId,
    AccountId targetAccountId,
    Money amount
) implements TransferEvent {}
