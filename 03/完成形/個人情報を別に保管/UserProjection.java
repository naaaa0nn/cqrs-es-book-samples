package org.example.cqrsesbooksamples.chapter03._33;

import java.time.Instant;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 登録イベントを、表示や訂正で個人情報を探すための照会行に変える
// ▶ @Component：Spring が個人情報の参照先を記録する投影を管理する
@Component
public class UserProjection {
    private final UserProjectionRepository repository;

    public UserProjection(UserProjectionRepository repository) {
        this.repository = repository;
    }

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、表示名と参照 ID を保存する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        repository.save(new UserProjectionEntity(
            event.userId(), event.personalInfoId(), event.displayName(), Instant.now()));
    }
}
