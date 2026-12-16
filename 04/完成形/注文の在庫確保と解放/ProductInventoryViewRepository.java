package org.example.cqrsesbooksamples.chapter04._20;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 商品別の照会行を保存し、商品 ID で探す操作を Spring Data JPA から得る
// ▶ @Repository：商品別の照会行を読み書きする、このリポジトリが Spring の永続化部品であることを示す
@Repository
public interface ProductInventoryViewRepository extends JpaRepository<ProductInventoryView, String> {
}
