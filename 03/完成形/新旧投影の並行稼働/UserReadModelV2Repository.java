package org.example.cqrsesbooksamples.chapter03._04;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ▶ 新版の投影が行を書き込み、新版の照会が ID で検索する窓口
// ▶ @Repository：Spring に新版の users_v2 を扱う永続化窓口と示す
@Repository
public interface UserReadModelV2Repository extends JpaRepository<UserReadModelV2, String> {
}
