package org.example.cqrsesbooksamples.chapter07.support;

import java.util.UUID;

// ▶ 支払いの開始前に、指定した ID の口座があるか問い合わせる
public record GetAccountQuery(UUID accountId) {}
