package org.example.cqrsesbooksamples.chapter03._33;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 投影が登録情報を書き、照会や訂正・削除がユーザの参照先を引く窓口
// ▶ @Repository：Spring に表示名と参照 ID を持つ行の永続化窓口と示す
@Repository
public interface UserProjectionRepository extends JpaRepository<UserProjectionEntity, String> {
}
