// 紙面照合: 3.37
package org.example.cqrsesbooksamples.chapter03._33;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ ユーザの登録・削除という事実を残し、登録時の別保管先は参照 ID で結ぶ
// ▶ @Aggregate：Axon の集約として登録し、ユーザの登録・削除コマンドを受ける
@Aggregate
public class UserAggregate {
    // ▶ @AggregateIdentifier：userId を Axon の集約 ID に指定し、読み書きする履歴を区別する
    @AggregateIdentifier
    private String userId;

    // ▶ Axon が履歴から userId を復元する前に空の集約を作る
    public UserAggregate() {
    }

    // ▶ @CommandHandler：Axon が RegisterUserCommand を受け、このコンストラクタで集約を作る
    @CommandHandler
    public UserAggregate(RegisterUserCommand cmd) {
        // イベントには個人情報の参照IDのみを含める
        var event = new UserRegisteredEvent(
            cmd.userId(),
            cmd.personalInfoId(),
            cmd.displayName()
        );
        // ▶ コンストラクタを抜けた直後に on が ID を設定し、コマンド処理のコミットで保存する
        AggregateLifecycle.apply(event);
    }

    // ▶ @CommandHandler：Axon が DeleteUserCommand を受け、復元した集約に削除の事実を記録させる
    @CommandHandler
    public void handle(DeleteUserCommand cmd) {
        // ▶ 別保管先の消去は呼び出し側が担い、ここでは削除の事実を履歴に積む
        AggregateLifecycle.apply(new UserDeletedEvent(cmd.userId()));
    }

    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が呼び、UserRegisteredEvent の ID を設定する
    @EventSourcingHandler
    public void on(UserRegisteredEvent event) {
        this.userId = event.userId();
    }
}
