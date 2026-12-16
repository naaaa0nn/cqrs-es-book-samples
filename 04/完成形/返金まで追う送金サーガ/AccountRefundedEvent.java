package org.example.cqrsesbooksamples.chapter04._37.events;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 送金元に資金を戻した事実。サーガが送金を失敗にできる合図になる
public record AccountRefundedEvent(AccountId accountId, Money amount, TransferId transferId) implements AccountEvent {}
