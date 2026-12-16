package org.example.cqrsesbooksamples.chapter07._09;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 支払いの追跡投影が、相関 ID で履歴つきの行を読み書きする窓口
// ▶ @Repository：Spring に支払いの追跡行を読み書きする永続化の型であることを示す
@Repository
public interface PaymentProcessTrackerRepository extends JpaRepository<PaymentProcessTracker, String> {
}
