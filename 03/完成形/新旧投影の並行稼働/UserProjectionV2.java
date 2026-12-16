// 紙面照合: 3.3
package org.example.cqrsesbooksamples.chapter03._04;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 登録を氏名と登録日時も扱う新形式に写し、切り替え先の照会に備える
// 新しいプロジェクション（v2）を別グループで起動
// ▶ @Component：Spring が新版の投影を購読先として管理する
@Component
// ▶ @ProcessingGroup：新版を user-projection-v2 に割り当て、v1 と別の処理位置を持たせる
@ProcessingGroup("user-projection-v2")
public class UserProjectionV2 {
    private final UserReadModelV2Repository repository;

    public UserProjectionV2(UserReadModelV2Repository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、氏名と登録日時も照会行に保存する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        // 新しいロジックで処理
        var model = new UserReadModelV2(
            event.userId(),
            event.fullName(),  // 新しい表示形式
            event.email(),
            event.registeredAt()  // 新しいプロパティ
        );
        repository.save(model);
    }
}
