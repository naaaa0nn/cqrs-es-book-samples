package org.example.cqrsesbooksamples.chapter04._37.events;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 送金元から引き落とせた事実。サーガが送金先へ入金を依頼する起点になる
public record AccountDebitedEvent(AccountId accountId, Money amount, TransferId transferId) implements AccountEvent {}
