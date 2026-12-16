package org.example.cqrsesbooksamples.chapter02._76;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 投影が登録を反映し、再構築の前に照会行を一掃する窓口
// ▶ @Repository：Spring に再構築対象の照会行を管理する窓口と示す
@Repository
public interface UserReadModelRepository extends JpaRepository<UserReadModel, String> {
}
