package org.example.cqrsesbooksamples.chapter07._01;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 照会と投影が、支払い ID で現在状態を読み書きする窓口
// ▶ @Repository：Spring に支払い状態を読み書きする永続化の型であることを示す
@Repository
public interface PaymentProcessStatusRepository extends JpaRepository<PaymentProcessStatus, String> {
}
