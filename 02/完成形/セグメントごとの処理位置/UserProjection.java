package org.example.cqrsesbooksamples.chapter02._63;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 登録イベントが処理されたことを、テストが ID の集合で観察できるようにする
// ▶ @Component：Spring が計測用の UserProjection を管理する
@Component
// ▶ @ProcessingGroup：この購読先を user-projection の処理グループに割り当てる
@ProcessingGroup("user-projection")
public class UserProjection {
    private final Set<String> handledUserIds = ConcurrentHashMap.newKeySet();

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、処理済み ID を記録する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        handledUserIds.add(event.userId());
    }

    public Set<String> handledUserIds() {
        return handledUserIds;
    }
}
