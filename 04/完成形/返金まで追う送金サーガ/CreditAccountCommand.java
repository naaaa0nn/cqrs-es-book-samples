package org.example.cqrsesbooksamples.chapter04._37.commands;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 引き落とし後に、指定した送金先口座への入金を依頼する
public record CreditAccountCommand(AccountId accountId, Money amount, TransferId transferId) {}
