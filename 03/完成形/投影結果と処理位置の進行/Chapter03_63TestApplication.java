package org.example.cqrsesbooksamples.chapter03._63;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

// ▶ ユーザの投影結果と、プロセッサの処理位置を観察するテストの起動点
// ▶ @SpringBootApplication：Spring Boot の起動設定にし、テスト用の投影とメモリ上の保存先を探索する
@SpringBootApplication
public class Chapter03_63TestApplication {

    // ▶ 書き込んだ照会行をテストがユーザ ID で確認できるようにする
    /** 旧 3.61のプロジェクションが使うテスト用のインメモリリポジトリ */
    // ▶ @Component：Spring が UserReadModelRepository の実装として管理する
    @Component
    static class InMemoryUserReadModelRepository implements UserReadModelRepository {
        private final Map<String, UserReadModel> store = new ConcurrentHashMap<>();

        // ▶ @Override：UserReadModelRepository の findById を実装する印。ID でメモリ上の行を探す
        @Override
        public Optional<UserReadModel> findById(String userId) {
            return Optional.ofNullable(store.get(userId));
        }

        // ▶ @Override：UserReadModelRepository の save を実装する印。照会行を ID ごとにメモリに置く
        @Override
        public UserReadModel save(UserReadModel model) {
            store.put(model.getUserId(), model);
            return model;
        }
    }

}
