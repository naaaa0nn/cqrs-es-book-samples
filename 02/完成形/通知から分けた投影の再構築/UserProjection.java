// 紙面照合: 2.60
package org.example.cqrsesbooksamples.chapter02._76;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;


// ▶ 登録の履歴から、ユーザ ID ごとに名前とメールを引けるようにする
// リードモデル更新専用（リビルド対象）
// ▶ @Component：Spring が照会用の行を管理する UserProjection を登録する
@Component
// ▶ @ProcessingGroup：投影を user-projection に割り当て、通知と別に再生できるようにする
@ProcessingGroup("user-projection")
public class UserProjection {
    private final UserReadModelRepository repository;

    public UserProjection(UserReadModelRepository repository) {
        this.repository = repository;
    }

    // ▶ @ResetHandler：Axon が処理位置のリセット時に呼び、再生に備えて旧照会行を消す
    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、通常処理でも再生でも照会行を保存する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        var model = new UserReadModel(
            event.userId(),
            event.name(),
            event.email()
        );
        repository.save(model);
    }
}
