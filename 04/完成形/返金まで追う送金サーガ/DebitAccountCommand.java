package org.example.cqrsesbooksamples.chapter04._37.commands;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 登録された送金を進めるため、送金元から指定額を引くよう依頼する
public record DebitAccountCommand(AccountId accountId, Money amount, TransferId transferId) {}
