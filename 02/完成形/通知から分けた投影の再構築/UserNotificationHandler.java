// 紙面照合: 2.60
package org.example.cqrsesbooksamples.chapter02._76;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 登録されたユーザのメールを歓迎通知の宛先として渡す
// 外部通知専用（リビルド対象外）
// ▶ @Component：Spring が UserNotificationHandler を管理する
@Component
// ▶ @ProcessingGroup：通知を user-notification に割り当て、投影とは別の処理位置を持たせる
@ProcessingGroup("user-notification")
public class UserNotificationHandler {
    private final NotificationService notificationService;

    public UserNotificationHandler(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると呼び、歓迎通知を依頼する
    @EventHandler
    public void on(UserRegisteredEvent event) {
        notificationService.sendWelcomeEmail(event.email());
    }
}
