package org.example.cqrsesbooksamples.chapter03._04;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 旧版の投影が行を書き込み、旧版の照会が ID で検索する窓口
// ▶ @Repository：Spring に旧版の users_v1 を扱う永続化窓口と示す
@Repository
public interface UserReadModelV1Repository extends JpaRepository<UserReadModelV1, String> {
}
