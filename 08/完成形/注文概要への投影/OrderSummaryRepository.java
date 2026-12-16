package org.example.cqrsesbooksamples.chapter08._15;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 注文概要の投影が、注文 ID で要約行を読み書きする窓口
// ▶ @Repository：Spring に注文概要を読み書きする永続化の型であることを示す
@Repository
public interface OrderSummaryRepository extends JpaRepository<OrderSummary, String> {
}
