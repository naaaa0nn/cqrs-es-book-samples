package org.example.cqrsesbooksamples.chapter03._41;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 指定位置からの再生で、どのユーザ ID が届いたかを観察する投影
// ▶ @Component：Spring が再生の観察用に CountingProjection を管理する
@Component
// ▶ @ProcessingGroup：この購読先を user-projection に割り当て、同グループを再生すると呼ばれる
@ProcessingGroup("user-projection")
public class CountingProjection {
    private final List<String> handledUserIds = new CopyOnWriteArrayList<>();

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、届いた ID を記録する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        handledUserIds.add(event.userId());
    }

    public List<String> handledUserIds() {
        return List.copyOf(handledUserIds);
    }
}
