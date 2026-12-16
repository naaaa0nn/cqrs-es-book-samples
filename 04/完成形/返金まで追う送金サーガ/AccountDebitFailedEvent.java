package org.example.cqrsesbooksamples.chapter04._37.events;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 引き落としを拒んだ理由を、口座と送金の ID に紐づけて伝える
public record AccountDebitFailedEvent(AccountId accountId, TransferId transferId, String reason) implements AccountEvent {}
