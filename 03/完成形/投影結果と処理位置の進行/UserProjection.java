package org.example.cqrsesbooksamples.chapter03._63;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// 削除済み（旧 3.61）
// ▶ ユーザの登録イベントを照会行に変える。保存先は起動側から受け取る
// ▶ @Component：Spring が登録を反映する UserProjection を管理する
@Component
// ▶ @ProcessingGroup：この購読先を user-projection に割り当て、その単位で処理位置を持つ
@ProcessingGroup("user-projection")
public class UserProjection {
    private final UserReadModelRepository repository;

    public UserProjection(UserReadModelRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、名前とメールを照会用に保存する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        var model = new UserReadModel(
            event.userId(),
            event.name(),
            event.email()
        );
        repository.save(model);
        // リードモデルの更新とトラッキングトークンの更新が
        // 同一トランザクションで実行される
    }
}
