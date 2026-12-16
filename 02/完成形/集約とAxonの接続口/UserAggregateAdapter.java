// 紙面照合: 2.14, 2.15, 2.17, 2.28
package org.example.cqrsesbooksamples.chapter02._19;

import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;


// ▶ Axon に届く指示を User の判断に渡し、返された事実を履歴に載せる
// ▶ @Aggregate：このクラスを Axon の集約として登録し、User のコマンドと履歴を扱う
@Aggregate
public class UserAggregateAdapter {
    // ▶ @AggregateIdentifier：User が持つ ID を、Axon が集約と履歴を識別する ID に指定する
    @AggregateIdentifier
    public String userId() {
        // ドメインオブジェクトから識別子を取得
        if (user == null) {
            return null;
        }
        return user.userId();
    }

    private User user;  // 集約の本体（ドメインオブジェクト）

    // ▶ Axon が履歴を適用する前に空のアダプターを用意する
    public UserAggregateAdapter() {
    }


    // ▶ @CommandHandler：Axon が CreateUserCommand を受け、このコンストラクタで集約を新しく作る
    @CommandHandler
    public UserAggregateAdapter(CreateUserCommand command) {
        // 新しいユーザIDを生成
        var userId = UUID.randomUUID().toString();

        // ドメインオブジェクトの静的メソッドを呼び出してイベントを生成
        var event = User.create(userId, command.name(), command.email());

        // イベントを適用
        // ▶ コンストラクタを抜けた直後に on が User を作る。保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(event);
    }


    // ▶ @CommandHandler：Axon が UpdateUserCommand を受け、復元した集約のアダプターでこのメソッドを呼ぶ
    @CommandHandler
    public void handle(UpdateUserCommand command) {
        // ドメインオブジェクトのメソッドを呼び出してイベントを生成
        var event = user.update(
            command.name(),
            command.email()
        );
        // イベントを適用
        AggregateLifecycle.apply(event);
    }

    // ▶ @CommandHandler：Axon が DeleteUserCommand を受け、復元した集約のアダプターで削除を依頼する
    @CommandHandler
    public void handle(DeleteUserCommand command) {
        AggregateLifecycle.apply(user.delete());
    }

    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が呼び、UserEvent を User の状態に反映する
    @EventSourcingHandler
    public void on(UserEvent event) {
        if (user != null) {
            // 既存のユーザに対するイベント適用
            user = user.applyEvent(event);
        } else {
            // 新規ユーザ作成の場合
            if (event instanceof UserCreatedEvent userCreated) {
                user = User.applyEvent(userCreated);
            } else {
                // ▶ 作成より先に別のイベントが来た履歴からは、User を復元できない
                throw new IllegalArgumentException("Event is not a UserCreatedEvent");
            }
        }
    }
}
