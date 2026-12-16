package org.example.cqrsesbooksamples.chapter03._63;

import java.util.Optional;

// ▶ 投影の保存先を切り離し、テストから ID で結果を取り出せる窓口
public interface UserReadModelRepository {
    Optional<UserReadModel> findById(String userId);

    UserReadModel save(UserReadModel model);
}
