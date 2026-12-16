package org.example.cqrsesbooksamples.chapter03._68;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 登録イベントを受け、失敗後の再試行が観察できるよう処理結果を記録する
// ▶ @Component：Spring が障害を再現する FlakyUserProjection を管理する
@Component
// ▶ @ProcessingGroup：この購読先を retry-projection に割り当て、その単位でエラー処理を設定する
@ProcessingGroup("retry-projection")
public class FlakyUserProjection {
    private final AtomicInteger attempts = new AtomicInteger();
    private final List<String> processedUserIds = new CopyOnWriteArrayList<>();

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、成功時だけ処理済み ID を記録する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        // 最初の2回は障害を模して失敗させる
        if (attempts.incrementAndGet() <= 2) {
            throw new IllegalStateException("一時的な障害");
        }
        processedUserIds.add(event.userId());
    }

    public int attempts() {
        return attempts.get();
    }

    public List<String> processedUserIds() {
        return processedUserIds;
    }
}
