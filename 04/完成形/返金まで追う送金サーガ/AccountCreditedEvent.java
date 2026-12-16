package org.example.cqrsesbooksamples.chapter04._37.events;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 送金先への入金が成立した事実。サーガが送金を完了させる起点になる
public record AccountCreditedEvent(AccountId accountId, Money amount, TransferId transferId) implements AccountEvent {}
