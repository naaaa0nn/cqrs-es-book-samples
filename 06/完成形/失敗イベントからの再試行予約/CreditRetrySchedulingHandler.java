// 紙面照合: 6.9
package org.example.cqrsesbooksamples.chapter06._10;

import java.time.Duration;

import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.axonframework.eventhandling.scheduling.EventScheduler;
import org.example.cqrsesbooksamples.chapter06._01.CreditMakePaymentFailedEvent;

// ▶ カード決済を何回まで、どれだけ間隔を空けて再試行するかを決める
/**
 * 失敗イベントを受けて、スケジューラに次の試行を預けるイベントハンドラ。
 */
public class CreditRetrySchedulingHandler {
    private static final int MAX_RETRY = 5;

    private final EventScheduler eventScheduler;
    private final EventGateway eventGateway;

    public CreditRetrySchedulingHandler(EventScheduler eventScheduler, EventGateway eventGateway) {
        this.eventScheduler = eventScheduler;
        this.eventGateway = eventGateway;
    }


    // ▶ @DisallowReplay：再生時は Axon がこのメソッドを呼ばず、再試行の再予約を防ぐ
    @DisallowReplay
    // ▶ @EventHandler：Axon が CreditMakePaymentFailedEvent を配信すると呼ばれ、再試行の可否を判断する
    @EventHandler
    public void on(CreditMakePaymentFailedEvent event) {
        var count = event.command().count();
        if (count >= MAX_RETRY) {
            // 上限に達したら再試行を打ち切り、運用フローへ引き渡す
            eventGateway.publish(new CreditMakePaymentCriticalErrorOccurredEvent());
            return;
        }

        // 指数バックオフ（5秒, 10秒, 20秒…上限60秒）で次の試行を予約する
        var delay = Math.min(5L << count, 60L);
        // ▶ 次の試行のカウントを予約イベントに入れ、再送後の失敗でも上限を判断できる
        var command = event.command().countUp();
        eventScheduler.schedule(
            Duration.ofSeconds(delay),
            new ExternalRetryRequestedEvent(command)
        );
    }
}
