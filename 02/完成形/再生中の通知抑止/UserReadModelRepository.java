package org.example.cqrsesbooksamples.chapter02._75;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 投影が登録済みのユーザを照会用に保存する窓口
// ▶ @Repository：Spring に登録の投影結果を保存する窓口と示す
@Repository
public interface UserReadModelRepository extends JpaRepository<UserReadModel, String> {
}
