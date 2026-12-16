package org.example.cqrsesbooksamples.chapter04._37.events;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 入金を拒まれた送金を示し、サーガが送金元への返金を選ぶ材料になる
public record AccountCreditFailedEvent(AccountId accountId, TransferId transferId, String reason) implements AccountEvent {}
