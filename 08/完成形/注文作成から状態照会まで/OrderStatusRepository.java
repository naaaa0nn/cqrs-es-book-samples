package org.example.cqrsesbooksamples.chapter08._21;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 注文状態の投影と照会が、注文 ID で行を読み書きする窓口
// ▶ @Repository：Spring に注文状態を読み書きする永続化の型であることを示す
@Repository
public interface OrderStatusRepository extends JpaRepository<OrderStatusEntry, String> {
}
