package org.example.cqrsesbooksamples.chapter06._01;

import java.math.BigDecimal;

// ▶ 銀行 API に振込を申し込む際、対象口座と金額を渡す
public record BankTransferRequest(AccountId accountId, BigDecimal amount) {}
