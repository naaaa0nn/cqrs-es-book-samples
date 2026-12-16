package org.example.cqrsesbooksamples.chapter06._24;

import java.util.UUID;

// ▶ 支払い ID を指定し、現在の状態の照会や、その後の更新の購読に使う
public record PaymentStatusQuery(UUID processId) {}
