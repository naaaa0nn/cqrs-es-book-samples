package org.example.cqrsesbooksamples.chapter06._01;

import java.util.UUID;

// ▶ 支払いの開始前に、指定の口座が照会側に登録済みか尋ねる
public record GetAccountQuery(UUID accountId) {}
