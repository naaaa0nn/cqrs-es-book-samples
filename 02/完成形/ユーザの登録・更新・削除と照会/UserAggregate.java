// 紙面照合: 2.2, 2.3, 2.27, 2.30, 2.36, 2.37, 2.40
package org.example.cqrsesbooksamples.chapter02._2;

import java.util.UUID;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

// ▶ ユーザの登録・更新・削除を判断する集約。結果はイベントとして残す
// ▶ @Aggregate：Axon がコマンドの受け手として登録し、履歴から状態を復元する
@Aggregate
public class UserAggregate {
    // ▶ @AggregateIdentifier：userId を、Axon がこの集約と履歴を識別する ID に指定する
    @AggregateIdentifier
    private String userId;  // 集約を一意に識別するID

    private boolean deleted;  // 削除フラグ

    // ▶ Axon が履歴を適用する前に空の集約を作るために使う
    public UserAggregate() {
    }


    // ▶ @CommandHandler：Axon が CreateUserCommand を受けて、このコンストラクタで集約を新しく作る
    @CommandHandler
    public UserAggregate(CreateUserCommand command) {
        // バリデーションやビジネスロジックの実行
        // ▶ メールが無ければ登録を拒み、履歴に登録の事実を残さない
        if (command.email() == null || command.email().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        var userId = UUID.randomUUID().toString();  // 新しいユーザIDを生成

        // イベントの発行と適用
        var event = new UserCreatedEvent(
            userId,
            command.name(),
            command.email()
        );

        // ▶ コンストラクタを抜けた直後に on が呼ばれる。保存はコマンド処理のコミットで確定する
        AggregateLifecycle.apply(event);  // イベントを適用して状態を変更
    }


    // ▶ @CommandHandler：Axon が UpdateUserCommand を受け、userId で復元した集約に更新の判断をさせる
    @CommandHandler
    public void handle(UpdateUserCommand command) {
        // 削除済みのユーザは更新できない
        if (deleted) {
            throw new IllegalStateException("Cannot update deleted user");
        }

        // ▶ 名前とメールの変更は、イベントを購読する UserProjection が照会行に反映する
        // ユーザ更新イベントを生成
        var event = new UserUpdatedEvent(
            command.userId(),
            command.name(),
            command.email()
        );

        // イベントを適用
        AggregateLifecycle.apply(event);
    }


    // ▶ @CommandHandler：Axon が DeleteUserCommand を受け、userId で復元した集約に削除の判断をさせる
    @CommandHandler
    public void handle(DeleteUserCommand command) {
        // すでに削除済みの場合
        if (this.deleted) {
            // 要件によって例外を投げるか、成功として扱うか決める
            // ▶ この例では既に削除済みなら成功として扱い、イベントを増やさない
            return;
        }

        // 削除イベントを生成して適用
        var event = new UserDeletedEvent(command.userId());
        AggregateLifecycle.apply(event);
    }

    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が呼び、UserCreatedEvent の ID を集約に設定する
    @EventSourcingHandler
    public void on(UserCreatedEvent event) {
        this.userId = event.userId();  // イベントからユーザIDを取得して状態を更新
    }

    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が UserUpdatedEvent で呼ぶ。集約の状態は変えない
    @EventSourcingHandler
    public void on(UserUpdatedEvent event) {
        // 特に何も更新する必要がない場合は空のメソッドでもOK
    }


    // ▶ @EventSourcingHandler：新規適用時と履歴からの復元時に Axon が呼び、UserDeletedEvent を削除状態に反映する
    @EventSourcingHandler
    public void on(UserDeletedEvent event) {
        this.deleted = true;  // 削除フラグをtrueに設定
    }
}
