package org.example.cqrsesbooksamples.chapter07.support;

import java.math.BigDecimal;
import java.util.UUID;

// ▶ 支払いの HTTP 受付で、口座・金額・決済方式をまとめて受け取る
public record PaymentsPostRequest(UUID accountId, BigDecimal amount, PaymentMethod paymentMethod) {}
