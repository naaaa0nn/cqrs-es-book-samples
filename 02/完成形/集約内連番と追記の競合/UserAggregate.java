package org.example.cqrsesbooksamples.chapter02._17;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

// ▶ 作成と更新を履歴に残す集約。ここでは連番と追記の衝突を観察する
// ▶ @Aggregate：Axon の集約として登録し、ユーザのコマンドを受けて履歴を管理する
@Aggregate
public class UserAggregate {
    // ▶ @AggregateIdentifier：userId を Axon の集約 ID に指定し、追記先の履歴を識別する
    @AggregateIdentifier
    private String userId;

    // ▶ Axon が履歴の先頭から適用するために空の集約を作る
    public UserAggregate() {
    }

    // ▶ @CommandHandler：Axon が CreateUserCommand を受け、このコンストラクタで集約を作る
    @CommandHandler
    public UserAggregate(CreateUserCommand command) {
        // ▶ コンストラクタを抜けた直後に作成イベントを反映し、コマンド処理のコミットで保存する
        apply(new UserCreatedEvent(UUID.randomUUID().toString(), command.name(), command.email()));
    }

    // ▶ @CommandHandler：Axon が UpdateUserCommand を受け、復元した集約で更新を履歴に続ける処理を呼ぶ
    @CommandHandler
    public void handle(UpdateUserCommand command) {
        // ▶ 更新の事実を同じユーザの履歴に積む。確定はコマンド処理のコミット時
        apply(new UserUpdatedEvent(command.userId(), command.name(), command.email()));
    }

    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が呼び、UserCreatedEvent の ID を設定する
    @EventSourcingHandler
    public void on(UserCreatedEvent event) {
        this.userId = event.userId();
    }
}
