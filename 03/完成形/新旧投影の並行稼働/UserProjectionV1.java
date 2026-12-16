// 紙面照合: 3.3
package org.example.cqrsesbooksamples.chapter03._04;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 登録を旧形式の名前とメールに写し、現行の照会を支える
// 既存のプロジェクション（v1）は稼働中
// ▶ @Component：Spring が旧版の投影を購読先として管理する
@Component
// ▶ @ProcessingGroup：旧版を user-projection-v1 に割り当て、v2 と別の処理位置を持たせる
@ProcessingGroup("user-projection-v1")
public class UserProjectionV1 {
    private final UserReadModelV1Repository repository;

    public UserProjectionV1(UserReadModelV1Repository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、旧形式の name で照会行を作る
    @EventHandler
    public void on(UserRegisteredEvent event) {
        var model = new UserReadModelV1(
            event.userId(),
            event.name(),
            event.email()
        );
        repository.save(model);
    }
}
