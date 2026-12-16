package org.example.cqrsesbooksamples.chapter03._67;

import java.math.BigDecimal;

// ▶ 注文通知を外部に依頼する窓口。再試行時に同じ依頼と分かるキーも受け取る
public interface ExternalApiClient {
    void notifyOrder(String idempotencyKey, String customerEmail, BigDecimal amount);
}
