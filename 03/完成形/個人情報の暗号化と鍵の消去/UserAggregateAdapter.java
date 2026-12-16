// 紙面照合: 3.39
package org.example.cqrsesbooksamples.chapter03._35;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ 登録コマンドを User に渡し、暗号化済みの登録イベントを履歴につなぐ
// ▶ @Aggregate：Axon の集約として登録し、登録コマンドを受けられるようにする
@Aggregate
public class UserAggregateAdapter {
    // ▶ @AggregateIdentifier：User の userId を、Axon が履歴を識別する集約 ID に指定する
    @AggregateIdentifier
    public String userId() {
        if (user == null) {
            return null;
        }
        return user.userId();
    }

    private User user;

    // ▶ Axon が履歴で状態を組み立てる前に空のアダプターを用意する
    public UserAggregateAdapter() {
    }

    // ▶ @CommandHandler：Axon が RegisterUserCommand を受け、このコンストラクタで集約を作る
    @CommandHandler
    public UserAggregateAdapter(RegisterUserCommand cmd) {
        var event = User.create(
            cmd.userId(),
            cmd.keyReference(),
            cmd.personalData()
        );
        // ▶ コンストラクタを抜けた直後に on が状態を作る。保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(event);
    }

    // ▶ @EventSourcingHandler：Axon が新規適用時と履歴復元時に UserRegisteredEvent で呼び、ID と鍵参照を保持する
    @EventSourcingHandler
    public void on(UserRegisteredEvent event) {
        user = User.applyEvent(event);
    }
}
