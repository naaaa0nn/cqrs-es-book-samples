package org.example.cqrsesbooksamples.chapter07._01;

import java.time.LocalDateTime;

// ▶ 状態照会で、支払い ID・現在状態・更新日時を依頼元に返す
public record PaymentProcessStatusResponse(
    String processId,
    PaymentProcessState currentState,
    LocalDateTime lastUpdated
) {}
