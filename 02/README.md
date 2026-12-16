# 第2章 集約の判断、イベントからの復元、投影（サンプルからの推定）

Java の全文：[第2章の完成形](完成形/README.md)

## 1. この章の核心

- 【公式】更新や削除を受け付けるかはコマンドのハンドラで決める。変更が決まると、起きたことをイベントにする。
- 【公式】新しい変更の反映と、保存済みイベントからの復元は、同じイベントソーシングハンドラを使う。
- 【公式】ユーザの名前やメールはイベントに残し、集約は後続の判断に必要な値だけを保持できる。検索に必要な値は別の読み取りモデルに投影する。
- 【公式】集約内での事実の順番と、投影がストアをどこまで読んだかは別々に管理する。
- 【独自例】保存時に読み込み時の版を照合すると、同じ履歴から下した二つの判断でイベント列が同時に更新されるのを防げる。

## 2. 公式サンプルの地図

【公式】`_02` のユーザ CRUD を入口にすると、HTTP から書く経路と投影を読む経路を行き来できる。集約で起きた事実の反映は `_02` の `UserAggregate.on`、ドメインの分離は `_19` の `User.applyEvent` と `UserAggregateAdapter.on` を開く。番号はファイルの置き場所に合わせた。

| 単位 | `src/main` の入口 | `src/test` の入口 | 読み取れること |
| --- | --- | --- | --- |
| `_01` | [`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_01/UserAggregate.java) | [`UserAggregateStructureTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_01/UserAggregateStructureTest.java) | 識別子と復元用の引数なしコンストラクタを持つ集約の骨格。 |
| `_02` | [`UserCrudApplication`](src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserCrudApplication.java)、[`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserAggregate.java)、[`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserProjection.java)、[`UserQueryHandler`](src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserQueryHandler.java)、[`UserController`](src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserController.java)、[`UsersController`](src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UsersController.java) | [`UserAggregateTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_02/UserAggregateTest.java)、[`UserCrudIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_02/UserCrudIntegrationTest.java)、[`UserControllersTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_02/UserControllersTest.java)、[`CreateUserCommandRecordTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_02/CreateUserCommandRecordTest.java) | HTTP からコマンドを送り、投影の行をクエリで読む。一連の実行入口。 |
| `_06` | [`CreateUserCommand`](src/main/java/org/example/cqrsesbooksamples/chapter02/_06/CreateUserCommand.java) | [`CreateUserCommandTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_06/CreateUserCommandTest.java) | 作成コマンドの入力項目と JavaBean 形式。 |
| `_07` | [`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_07/UserAggregate.java) | [`UserAggregateTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_07/UserAggregateTest.java) | コンストラクタが作成コマンドを受けてイベントを発生させる。 |
| `_09` | [`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_09/UserAggregate.java)、[`CreateUserResult`](src/main/java/org/example/cqrsesbooksamples/chapter02/_09/CreateUserResult.java) | [`CreationPolicyTypesTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_09/CreationPolicyTypesTest.java)、[`UserAggregateCreationPolicyTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_09/UserAggregateCreationPolicyTest.java)、[`CreateIfMissingWithoutIdentifierIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_09/CreateIfMissingWithoutIdentifierIntegrationTest.java) | 作成ポリシーを付けたメソッド、戻り値と対象 ID がない場合。 |
| `_13` | [`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_13/UserAggregate.java) | [`UserAggregateTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_13/UserAggregateTest.java) | 作成イベントに含まれる値と、復元で識別子に写す値。 |
| `_14` | [`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_14/UserAggregate.java) | [`UserAggregateTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_14/UserAggregateTest.java) | 作成・更新・削除それぞれのコマンドと反映。 |
| `_17` | ― | [`EventStoreSequenceIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_17/EventStoreSequenceIntegrationTest.java) | 集約内で連番を振る単位と、ストア全体の位置の違い。 |
| `_19` | [`User`](src/main/java/org/example/cqrsesbooksamples/chapter02/_19/User.java)、[`UserAggregateAdapter`](src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UserAggregateAdapter.java) | [`UserAggregateAdapterTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_19/UserAggregateAdapterTest.java) | ドメインの判断と反映を Axon の呼び出し口へ接続する。 |
| `_21` | [`User`](src/main/java/org/example/cqrsesbooksamples/chapter02/_21/User.java) | [`UserTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_21/UserTest.java) | 作成の入力を検査し、過去の作成イベントから状態を作る。 |
| `_34` | [`User`](src/main/java/org/example/cqrsesbooksamples/chapter02/_34/User.java) | [`UserTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_34/UserTest.java) | 作成イベントを返す処理と、その事実を適用する処理。 |
| `_36` | [`User`](src/main/java/org/example/cqrsesbooksamples/chapter02/_36/User.java) | [`UserTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_36/UserTest.java) | 更新イベントにデータを残し、集約は識別子だけを保持する。 |
| `_37` | [`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_37/UserAggregate.java) | [`UserAggregateTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_37/UserAggregateTest.java) | 名前とメールを比較し、変わった項目ごとのイベントを起こす。 |
| `_39` | [`User`](src/main/java/org/example/cqrsesbooksamples/chapter02/_39/User.java) | [`UserTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_39/UserTest.java) | 識別子だけで判断できる例で、更新イベントの適用では同じ状態を返す。 |
| `_45` | [`UserAggregateAdapter`](src/main/java/org/example/cqrsesbooksamples/chapter02/_45/UserAggregateAdapter.java)、[`User`](src/main/java/org/example/cqrsesbooksamples/chapter02/_45/User.java) | [`UserAggregateAdapterTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_45/UserAggregateAdapterTest.java) | 先頭の作成イベントから初期状態を作り、後続イベントを委ねる。 |
| `_54` | [`OrderAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter02/_54/OrderAggregate.java)、[`OrderProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_54/OrderProjection.java) | [`OrderAggregateTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_54/OrderAggregateTest.java)、[`OrderProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_54/OrderProjectionTest.java) | 注文イベントを、集約側の復元と読み取り行の作成に使う。 |
| `_55` | ― | [`DomainEventEntryDdlTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_55/DomainEventEntryDdlTest.java) | JPA で扱うイベント行と集約内連番の制約を確かめる。 |
| `_60` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_60/UserProjection.java)、[`UserNotificationHandler`](src/main/java/org/example/cqrsesbooksamples/chapter02/_60/UserNotificationHandler.java) | [`EventHandlerOrderIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_60/EventHandlerOrderIntegrationTest.java)、[`NotificationServiceTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_60/NotificationServiceTest.java) | 同じグループで投影と通知の呼び出し順を指定する。 |
| `_61` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_61/UserProjection.java)、[`OrderProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_61/OrderProjection.java) | [`ProjectionSeparationIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_61/ProjectionSeparationIntegrationTest.java) | ユーザと注文の投影をそれぞれの処理単位に置く。 |
| `_62/defaults` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_62/defaults/UserProjection.java) | [`ProcessingGroupNamingTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_62/ProcessingGroupNamingTest.java) | 指定を省いた場合の処理グループ名。 |
| `_62/named` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_62/named/UserProjection.java)、[`UserSummaryProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_62/named/UserSummaryProjection.java) | [`ProcessingGroupNamingTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_62/ProcessingGroupNamingTest.java) | 明示した処理グループ名でハンドラをまとめる。 |
| `_63` | ― | [`TokenEntryAndSegmentIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_63/TokenEntryAndSegmentIntegrationTest.java) | 処理グループ・セグメントごとのトークン保存。 |
| `_68` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter02/_68/AxonConfig.java) | [`SegmentConfigIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_68/SegmentConfigIntegrationTest.java) | 初期セグメント数の設定。 |
| `_71` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_71/UserProjection.java) | [`UserProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_71/UserProjectionTest.java) | 投影の氏名を名、姓の順に結合した例。 |
| `_72` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_72/UserProjection.java) | [`UserProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_72/UserProjectionTest.java) | 同じイベントから姓、名の順に作り直す例。 |
| `_73` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_73/UserProjection.java)、[`ProjectionManagementService`](src/main/java/org/example/cqrsesbooksamples/chapter02/_73/ProjectionManagementService.java) | [`RebuildIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_73/RebuildIntegrationTest.java) | 停止・リセット・再開で投影を作り直す。 |
| `_75` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_75/UserProjection.java) | [`ReplayStatusTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_75/ReplayStatusTest.java) | リプレイ中は読み取り行を作り、通知を抑える。 |
| `_76` | [`ProjectionManagementService`](src/main/java/org/example/cqrsesbooksamples/chapter02/_76/ProjectionManagementService.java)、[`UserNotificationHandler`](src/main/java/org/example/cqrsesbooksamples/chapter02/_76/UserNotificationHandler.java) | [`ProjectionResetScopeIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_76/ProjectionResetScopeIntegrationTest.java) | 投影だけをリセットし、別グループの通知から切り離す。 |
| `_79` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_79/UserProjection.java)、[`OrderProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_79/OrderProjection.java)、[`InventoryProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_79/InventoryProjection.java) | [`ProcessingGroupSplitTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_79/ProcessingGroupSplitTest.java) | 対象業務ごとのグループ名。 |
| `_80` | [`DailySalesReportProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_80/DailySalesReportProjection.java)、[`RealtimeOrderStatusProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_80/RealtimeOrderStatusProjection.java) | [`ProcessingCharacteristicsSplitTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_80/ProcessingCharacteristicsSplitTest.java) | バッチとリアルタイムの処理特性ごとのグループ名。 |
| `_81` | [`CoreBusinessProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_81/CoreBusinessProjection.java)、[`NewFeatureProjection`](src/main/java/org/example/cqrsesbooksamples/chapter02/_81/NewFeatureProjection.java) | [`StabilitySplitTest`](src/test/java/org/example/cqrsesbooksamples/chapter02/_81/StabilitySplitTest.java) | 安定した機能と新機能で処理グループを分ける。 |
| `config` | [`FullyQualifiedBeanNameGenerator`](src/main/java/org/example/cqrsesbooksamples/chapter02/config/FullyQualifiedBeanNameGenerator.java) | ― | 完全修飾名で Bean 名の衝突を避ける起動補助。 |

【公式】[イベントストアの DDL](snippets/domain-event-entry.sql) は `global_index` を主キーとし、`(aggregate_identifier, sequence_number)` を一意にする。前者はストア全体の位置、後者は同じ集約で事実を並べる順番に対応する。[アプリケーション設定](src/main/resources/application.properties) は起動・実行条件の参照先。

## 3. Java を読むための最小限

【公式】依存は Axon **4.13.1**。[`@Aggregate` と `@AggregateIdentifier` の例](src/main/java/org/example/cqrsesbooksamples/chapter02/_01/UserAggregate.java)、[バージョン設定](../build.gradle.kts#L38-L44) を参照。

- `@CommandHandler` のコンストラクタは集約を作成する入口。既存集約を操作するコマンドでは、`@TargetAggregateIdentifier` の値を使って Axon が対象を探し、対応するメソッドへ渡す。`_09` は作成条件を `@CreationPolicy` で指定する別例。
- 作成用コンストラクタは新規イベントを `AggregateLifecycle.apply(event)` に渡す。`@EventSourcingHandler` を付けた作成イベントの `on` は識別子をセットする。集約には引数なしコンストラクタもある。Axon 内部での復元時の呼び出し順と追記のタイミングはサンプルから確認できない。
- `@EventHandler` はイベントを受ける投影や通知の入口。 `@ProcessingGroup` はプロセッサへ割り当てるハンドラのまとまりを決める。 `@QueryHandler` は読み取り要求を受け、投影済みのデータを返す。

## 4. 公式コードを読む

### 集約が削除を判断し、イベントが状態を変える

【公式】[UserAggregate.java](src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserAggregate.java#L62-L89)

全文：[UserAggregate.java](完成形/ユーザの登録・更新・削除と照会/UserAggregate.java)

~~~java
    @CommandHandler
    public void handle(DeleteUserCommand command) {
        // すでに削除済みの場合
        if (this.deleted) {
            // 要件によって例外を投げるか、成功として扱うか決める
            return;
        }

        // 削除イベントを生成して適用
        var event = new UserDeletedEvent(command.userId());
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(UserCreatedEvent event) {
        this.userId = event.userId();  // イベントからユーザIDを取得して状態を更新
    }

    @EventSourcingHandler
    public void on(UserUpdatedEvent event) {
        // 特に何も更新する必要がない場合は空のメソッドでもOK
    }


    @EventSourcingHandler
    public void on(UserDeletedEvent event) {
        this.deleted = true;  // 削除フラグをtrueに設定
    }
~~~

| 行 | 集約の役割 |
| --- | --- |
| 62–68 | 削除済みかどうかを判断する。再削除はそのまま戻るため、2件目の削除イベントは起きない。 |
| 70–73 | 通った判断を `UserDeletedEvent` にする。`AggregateLifecycle.apply` が、型に対応する反映処理を呼び、保存対象にする。 |
| 75–83 | 作成から ID を復元する。更新イベントの名前やメールは、以後の判断に使わないので集約に保持しない。 |
| 86–89 | 削除という事実を `deleted` に写す。履歴を読み直した場合も同じ反映で削除済みを復元する。 |

【独自例】[`User.Delete`、`raise`、`apply`](go/user.go) がこの順に対応する。Go の再削除は `ErrDeleted` を返す。イベントを追加しない点は共通する。

### ドメインの判断と反映を、Axon に依存しない型に置く

【公式】[User.java](src/main/java/org/example/cqrsesbooksamples/chapter02/_19/User.java#L19-L48)

全文：[User.java](完成形/集約とAxonの接続口/User.java)

~~~java
    public UserUpdatedEvent update(String name, String email) {
        // 削除済みのユーザは更新できない
        if (deleted) {
            throw new IllegalStateException("Cannot update deleted user");
        }

        // 更新イベントを生成して返却
        return new UserUpdatedEvent(userId, name, email);
    }

    // ユーザ削除メソッド
    public UserDeletedEvent delete() {
        return new UserDeletedEvent(userId);
    }

    // イベントの適用（静的メソッド - 新規作成用）
    public static User applyEvent(UserCreatedEvent event) {
        return new User(event.userId(), false);
    }

    // イベント適用（インスタンスメソッド）

    public User applyEvent(UserEvent event) {
        return switch (event) {
            case UserCreatedEvent userCreatedEvent -> applyEvent(userCreatedEvent);
            case UserUpdatedEvent _ -> this; // 現状、更新イベントのデータは活用していないのでそのまま返却する
            case UserDeletedEvent _ -> new User(userId, true);  // 削除イベントの場合は削除フラグをtrueにした新しいインスタンスを返す
            default -> throw new IllegalStateException("Unexpected event: " + event);
        };
    }
~~~

| 行 | ドメインの役割 |
| --- | --- |
| 19–27 | 削除済みなら更新を拒否し、通ったときだけ更新イベントを返す。ここでは状態の代入もイベントの保存も行わない。 |
| 29–32 | `delete` は削除イベントを返す。この例のメソッドには再削除の検査がない。 |
| 34–37、41–47 | 作成なら ID と未削除で初期化し、更新なら同じ値を返す。削除時はフラグを立てた新しい `User` を返す。ここでの `record` は ID とフラグを持つ不変の値として読めばよい。 |

【独自例】[`User.Rename` と `User.Delete`](go/user.go) が判断を持ち、同じ型の `apply` が反映を持つ。Go は新しい値を返す代わりに、その操作でロードした集約を書き換える。

### 接続口は発生時と復元時に同じドメインの反映を使う

【公式】[UserAggregateAdapter.java](src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UserAggregateAdapter.java#L54-L72)

全文：[UserAggregateAdapter.java](完成形/集約とAxonの接続口/UserAggregateAdapter.java)

~~~java
    @CommandHandler
    public void handle(DeleteUserCommand command) {
        AggregateLifecycle.apply(user.delete());
    }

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
                throw new IllegalArgumentException("Event is not a UserCreatedEvent");
            }
        }
    }
~~~

| 行 | Axon との接続口の役割 |
| --- | --- |
| 54–57 | コマンド側は `user.delete()` にイベントを作らせ、Axon に渡す。ここで `user` の値を直接更新する必要はない。 |
| 59–63 | Axon から事実を受け、反映結果で保持している `User` を差し替える。この入口は新規イベントと復元で共通する。 |
| 64–71 | 空の状態からは作成イベントを使って初期化する。先頭が別のイベントなら履歴を解釈できない。 |

【公式】3つのサンプルで、Axon への接続とドメインの決まりの置き場所がどう変わるかを追う。

| サンプル | 何が変わり、なぜ分けるか |
| --- | --- |
| `_02` | 1つの `UserAggregate` に判断、反映、Axon の注釈がそろう。CRUD の書き込みを同じクラスで追える。 |
| `_19` | `User` が判断と反映を持ち、`UserAggregateAdapter` がコマンドとイベントを中継する。これで判断と反映を Axon の起動と切り離して呼べる。 |
| `_45` | 「削除済み（旧 2.45）」と記された断片に、接続口が先頭の作成イベントと後続を振り分ける形が残る。この断片のドメインは作成と更新を扱い、接続口にはコマンドハンドラがない。分離が復元にも及ぶことを読める。 [`UserAggregateAdapter.on`](src/main/java/org/example/cqrsesbooksamples/chapter02/_45/UserAggregateAdapter.java#L6-L24)、[`User.applyEvent`](src/main/java/org/example/cqrsesbooksamples/chapter02/_45/User.java#L17-L29) |

【独自例】Go の [`application.Delete`](go/application/delete.go) がコマンドを届け、[`Store.Load`](go/store.go) と [`Rehydrate`](go/user.go) が履歴を集約の反映に届ける。新規イベントを受け渡して未保存イベントの列に追加する部分は集約内の `raise`。フレームワーク非依存の `User` を中心に、ユースケースとリポジトリが別々の入口を受け持つ。

### 投影は再生しても歓迎通知は再送しない

【公式】[UserProjection.java](src/main/java/org/example/cqrsesbooksamples/chapter02/_75/UserProjection.java#L21-L34)

全文：[UserProjection.java](完成形/再生中の通知抑止/UserProjection.java)

~~~java
    @EventHandler
    public void on(UserRegisteredEvent event, ReplayStatus replayStatus) {
        var model = new UserReadModel(
            event.userId(),
            event.name(),
            event.email()
        );
        repository.save(model);

        // リプレイ中は外部通知をスキップ
        if (!replayStatus.isReplay()) {
            notificationService.sendWelcomeEmail(event.email());
        }
    }
~~~

| 行 | 投影と副作用の扱い |
| --- | --- |
| 21–22 | プロセッサが登録イベントと、その配信が再生中かを示す `ReplayStatus` を渡す。集約の復元とは別の入口。 |
| 23–28 | 配信の種類に関係なく読み取り行を保存する。再生中にもこれを行うので投影を作り直せる。 |
| 30–33 | 通常配信だけで歓迎通知を送る。再生の判定は通常配信の再試行に対する重複排除とは別の問題。 |

【独自例】[`Project`](go/store.go) が対応するのは読み取り結果を作る部分。通知を持たないため、再生中の通知抑止は公式コードで確かめる。処理位置を持つ読み取り側は[第3章の `Processor.Step`](../03/go/processor.go) で試せる。

## 5. 実際の値で追う

| 手順 | 【公式】`_02` の呼び出し | 【独自例】Go の呼び出しと値 |
| --- | --- | --- |
| 作成 | `UserAggregate(CreateUserCommand)` が入力を確認し、採番して `UserCreatedEvent` を適用する。 | `CreateUser("u-1", "ミナ")` が `UserCreated` を起こす。版は1、期待版は0。 `Store.Save` が最初の1件を追記する。 |
| 復元 | `on(UserCreatedEvent)` が識別子を設定する。 | `Store.Load("u-1")` が `Rehydrate` を呼び、`apply` で ID を設定する。版は1、未保存イベントの列は空。 |
| 改名 | `handle(UpdateUserCommand)` が削除済みか調べ、`UserUpdatedEvent` を適用する。 | `Rename("レナ")` が `UserRenamed` を起こす。集約に名前は保持せず、版は2になる。 `Save` の期待版は1。 |
| 検索 | `UserProjection.on(UserUpdatedEvent)` が読み取り行を更新し、`UserQueryHandler.handle` が返す。 | `Project(store.Events("u-1"))` が `("レナ", true)` を返す。 |
| 削除 | `handle(DeleteUserCommand)` が `UserDeletedEvent` を適用する。集約は削除済みにし、投影は行を消す。 | `application.Delete(store, "u-1")` で `UserDeleted` を追記する。期待版は2、保存後の版は3。 `Project` は `("", false)` を返す。 |
| 再削除 | `handle(DeleteUserCommand)` は削除済みなら何も起こさずに戻る。 | `application.Delete` は版3から削除済みを復元し、`ErrDeleted` を返す。イベント列は3件のまま。 |

この表の Go の版は適用済み件数で、空なら0、最初の事実を適用すると1。 `_17` の Axon の集約内連番は最初が0。ここでの期待版は読み込んだ時点のイベント件数を表す。

### 書き込み完了と投影完了は別の時点になる

【公式】`_02` の CRUD テストは `sendAndWait` で改名コマンドの完了を待った後、検索で新しい名前が読めるまで待つ。コマンドの完了直後は、プロセッサが未処理なら古い名前が返りうる。集約内の連番は一人分の履歴を並べ、プロセッサのトークンは複数の集約にまたがるストリームのどこまで読んだかを示す。 [CRUD テスト](src/test/java/org/example/cqrsesbooksamples/chapter02/_02/UserCrudIntegrationTest.java#L45-L77)、[連番のテスト](src/test/java/org/example/cqrsesbooksamples/chapter02/_17/EventStoreSequenceIntegrationTest.java)

【独自例】`u-1` の改名が確定し、ストア全体の位置42にイベントが追加されたとする。投影が位置41まで処理した時点の検索結果は「ミナ」。処理位置が42まで進むと「レナ」になる。一方、Go の `Project(store.Events("u-1"))` は保存済みの2件をその場で読むため、即座に「レナ」になる。

【公式】`_73` は投影を空にして再構築し、`_76` は通知とは別のプロセッサを対象にリセットする。`_75` のように同じハンドラで投影と通知を扱う構成では、再生中も投影を更新しつつ通知だけ抑える。 [再構築](src/main/java/org/example/cqrsesbooksamples/chapter02/_73/UserProjection.java)、[リセットの対象](src/main/java/org/example/cqrsesbooksamples/chapter02/_76/ProjectionManagementService.java)

## 6. Axon の自動処理と Go の明示処理の対応表

| 【公式】Axon 4 系の手順 | 【独自例】Go の明示処理 |
| --- | --- |
| コマンドを対象集約と `@CommandHandler` に振り分ける | ユースケースが ID で `Store.Load` し、対象の `User.Delete` を呼ぶ |
| `AggregateLifecycle.apply` で新規イベントを集約へ適用し、保存対象にする | `raise` が `apply` を呼んで、未保存の列に積む |
| 既存の集約を読み出すときに、過去のイベントを `@EventSourcingHandler` に順に渡す | `Store.Load` から `Rehydrate` を呼び、`apply` を順に実行する |
| イベントソーシング用のリポジトリがイベント保存を扱う。DDL には集約内連番の一意制約がある | `Store.Save` が期待版とストア側の件数の一致を確認し、未保存イベントを追記する |
| プロセッサが `@EventHandler` にイベントを渡し、クエリは投影済みの行を読む | `Project` を保存済みの列に実行し、検索結果をその場で組み立てる |

## 7. Go 実装の解説

### ユースケースが呼ぶ集約のメソッドは一つでよい

~~~mermaid
sequenceDiagram
    participant Case as 削除ユースケース
    participant Restore as Rehydrate
    participant User as 集約 User
    alt 新しい削除
        Case->>User: Delete()
        User->>User: raise(UserDeleted) [判断が通る]
        User->>User: apply(UserDeleted)
        Note right of User: 未保存の列に積む
    else 履歴から復元
        Restore->>User: apply(保存済みイベント)
        Note right of User: 列の順に反映する
    end
~~~

【独自例】**コマンドとイベントのハンドラを分けても、この Go 実装では凝集性は下がらない。** [削除ユースケース](go/application/delete.go) が呼ぶ集約の公開メソッドは `Delete` 一つ。判断が通れば、同じ `User` 型の `raise` が `apply` を呼び、未保存イベントを積む。判断と反映を呼び出し側が個別に組み立てる形では、呼び出し側が順序や組み合わせを知る必要がある。この例では反映を集約の操作に閉じ込めている。[`User` と `Rehydrate`](go/user.go)

`apply` を呼ぶのは `raise` と `Rehydrate` の二か所。復元時には、すでに起きた事実を状態に写す。現行のコマンドルールで過去の事実を拒否すると、正しく記録した履歴を読めなくなる。イベント型や ID が合わない列は、状態を復元できないので `Rehydrate` がエラーを返す。

削除済みかどうかを判断するために、集約に `deleted` を持つ。名前はその判断にも改名の入力チェックにも使わないので、イベントと読み取り側に持つ。`Store.Save` は期待版の照合と追記を同じロック内で行い、追記に成功した場合に未保存イベントの列を空にする。[`Store` と `Project`](go/store.go)

### 現在行から復元する場合に変わること

| 観点 | 【独自例】状態保存＋イベント記録 | 【独自例】イベントソーシング |
| --- | --- | --- |
| 書き込みの基準 | `StateStore.Load` が現在行を返し、`Delete` は削除フラグと版を上書きする | `Store.Load` が保存済みの列を読み、`Rehydrate` で状態を作る |
| 保存の形 | 現在行を更新し、削除イベントを別途記録する | 集約の保存はイベント追記で行う |
| 履歴と監査 | 個別に記録した変更までたどれる。現在行と変更記録を同時に確定する必要がある | 過去の変更を列からたどれる。監査で必要な理由や実行主体は別途設計する |
| 照会 | 現在行を直接検索できる。別の照会モデルをイベントから再構築できる範囲は記録内容に依存する | 検索に必要な事実をイベント列に残せば、その列から読み取りモデルを再構築できる |

【独自例】[`StateStore`](go/state.go) は作成イベントがない既存の現在行からでも削除を判断できる。[`TestStateStoreLoadsCurrentRowWithNoCreationEvent`](go/replay_test.go) は仮の版7の行を読み、削除後の版8を検査する。

## 8. 動かし方

リポジトリのルートで実行する。

~~~bash
go test ./02/...
~~~

## 9. 失敗例と試す問い

- 【独自例】過去に1文字名の「凛」が認められた履歴は、現在の2文字以上ルールの下でも復元できる。現行の検証を組み込んだ壊れた `apply` は2件目で止まる。[`TestCurrentRuleWouldBreakReplay`](go/replay_test.go)
- 【独自例】`TestDeleteThroughUseCase` は2回目の削除の拒否を確かめる。`TestConcurrentUpdatesOnlyOneAppends` では、改名と削除の両方が版1から判断に成功し、先に保存した側だけが版2に進む。後から保存した側は期待版1に対する実際の版2を検出し、`ErrConflict` になる。 [削除と並行保存のテスト](go/user_test.go)

1. `apply` の `UserDeleted` でフラグを立てなかったら、二回目の削除で何が保存されるか。
2. 同時更新の失敗側をやり直すとき、版だけ更新して追記する場合と、再ロードして判断する場合とで、削除が先に保存されていたケースはどう変わるか。
3. 名前を変更した事実をイベントから消したとき、集約の判断と検索結果にはどんな違いが出るか。
4. 第3章の `Processor` でイベントを追記した直後と `Step` の後を比べる。改名なら、読み取り側が古い名前を返すのはどちらの時点か。

## 10. 簡略化と限界

【独自例】単一プロセスのメモリに履歴を置き、集約のインスタンスは操作ごとに取得する。永続ストアでは、書き手が複数プロセスにいても期待版の照合と追記が一体となる仕組みが要る。競合後に再試行する場合は、最新の列から復元してコマンドを判断し直す。

`Project` は一人分の列を毎回すべて読む。永続化した非同期の投影では、処理位置、再生に伴う副作用、重複実行、読み取りの遅延を扱う。状態保存の模型は単一実行者を前提とし、現在行とイベント記録を DB で確定する処理は扱わない。

## 11. 抜けの点検

- `src/main` の `_01`、`_02`、`_06`、`_07`、`_09`、`_13`、`_14`、`_19`、`_21`、`_34`、`_36`、`_37`、`_39`、`_45`、`_54`、`_60`、`_61`、`_62/defaults`、`_62/named`、`_68`、`_71`、`_72`、`_73`、`_75`、`_76`、`_79`、`_80`、`_81` は第2節。 `_62` は二つの設定例に分けた。 `config` と `src/main/resources` は起動補助として同節に参照を載せた。
- `src/test` の `_01`、`_02`、`_06`、`_07`、`_09`、`_13`、`_14`、`_17`、`_19`、`_21`、`_34`、`_36`、`_37`、`_39`、`_45`、`_54`、`_55`、`_60`、`_61`、`_62`、`_63`、`_68`、`_71`、`_72`、`_73`、`_75`、`_76`、`_79`、`_80`、`_81`、および `snippets` の DDL は第2節。
- 第4節は `_02`、`_19`、`_45` の集約と `_75` の再生を扱う。第5節は `_02`、`_17`、`_73`、`_76` を使って履歴と投影の位置を区別する。他の単位は第2節の地図で扱う。HTTP と Spring の起動条件、作成ポリシーの設定差、処理グループへの割り当てや通知の配送は、判断・反映・復元を追う Go の模型から省いた。セグメントと再構築の実験は[第3章](../03/README.md)で扱う。
