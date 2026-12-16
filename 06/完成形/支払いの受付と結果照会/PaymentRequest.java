package org.example.cqrsesbooksamples.chapter06._24;

import java.math.BigDecimal;
import java.util.UUID;

import org.example.cqrsesbooksamples.chapter06._01.PaymentMethod;

// ▶ 結果まで待つ支払い API が受け取る口座・金額・手段
public record PaymentRequest(UUID accountId, BigDecimal amount, PaymentMethod method) {}
