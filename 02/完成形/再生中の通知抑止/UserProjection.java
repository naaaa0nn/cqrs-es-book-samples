// 紙面照合: 2.59
package org.example.cqrsesbooksamples.chapter02._75;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ReplayStatus;
import org.springframework.stereotype.Component;

// ▶ 登録イベントから照会行を作り、通常の処理なら歓迎通知も依頼する
// ▶ @Component：Spring が照会行と通知を扱う購読側の部品を管理する
@Component
// ▶ @ProcessingGroup：この購読先を user-projection-replay-aware に割り当て、処理位置を管理する
@ProcessingGroup("user-projection-replay-aware")
public class UserProjection {
    private final UserReadModelRepository repository;
    private final NotificationService notificationService;

    public UserProjection(UserReadModelRepository repository, NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }


    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、再生状態も渡す
    @EventHandler
    public void on(UserRegisteredEvent event, ReplayStatus replayStatus) {
        var model = new UserReadModel(
            event.userId(),
            event.name(),
            event.email()
        );
        // ▶ 再生時にも照会行が必要なので、通知を判断する前に保存する
        repository.save(model);

        // リプレイ中は外部通知をスキップ
        // ▶ Axon が渡した処理状態で、通知が必要な新規分かを判定する
        if (!replayStatus.isReplay()) {
            notificationService.sendWelcomeEmail(event.email());
        }
    }
}
