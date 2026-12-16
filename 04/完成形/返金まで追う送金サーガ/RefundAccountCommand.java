package org.example.cqrsesbooksamples.chapter04._37.commands;

import org.example.cqrsesbooksamples.chapter04._34.AccountId;
import org.example.cqrsesbooksamples.chapter04._34.Money;
import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 入金失敗を受け、引き落とした額を送金元に戻す依頼
public record RefundAccountCommand(AccountId accountId, Money amount, TransferId transferId) {}
