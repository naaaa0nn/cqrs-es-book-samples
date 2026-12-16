package org.example.cqrsesbooksamples.chapter06._24;

import java.util.UUID;

// ▶ 結果まで待つ API が、支払い ID と確定した照会状態を返すための値
public record PaymentResult(UUID processId, PaymentStatus status) {}
