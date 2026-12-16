# 第2章 Java の完成形

六つの例を掲載しています。書き込みと読み取りが分かれる位置をつかむには、ユーザの登録・更新・削除と照会から読んでください。

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` 側です。

| テーマ | 答える問い | 最初に読むファイル | この例で追える範囲 |
| --- | --- | --- | --- |
| [ユーザの登録・更新・削除と照会](ユーザの登録・更新・削除と照会/) | HTTP の書き込みを受けてから、イベントの結果を照会で読めるまでに誰が何をしますか。 | [UserController.java](ユーザの登録・更新・削除と照会/UserController.java) | HTTP からのコマンド送信、集約、イベント、非同期の投影、照会がそろう例です。 |
| [集約とAxonの接続口](集約とAxonの接続口/) | ドメインの判断と履歴の反映を Axon からどう分けますか。 | [UserAggregateAdapter.java](集約とAxonの接続口/UserAggregateAdapter.java) | 作成に加え更新と削除も含め、ドメインが返した事実をアダプターが Axon に渡す流れを追えます。 |
| [再生中の通知抑止](再生中の通知抑止/) | 一つのハンドラで投影と通知を扱うとき、再生中の通知をどう止めますか。 | [UserProjection.java](再生中の通知抑止/UserProjection.java) | 投影への保存は常に行い、通知だけを再生状態で分岐します。 |
| [通知から分けた投影の再構築](通知から分けた投影の再構築/) | 通知の処理位置を保ったまま投影だけをどう作り直しますか。 | [ProjectionManagementService.java](通知から分けた投影の再構築/ProjectionManagementService.java) | 投影と通知を別グループに分け、管理サービスが投影だけにリセットを依頼します。 |
| [集約内連番と追記の競合](集約内連番と追記の競合/) | 集約の履歴はどう並び、同じ連番へ追記したときはどうなりますか。 | [EventStoreSequenceIntegrationTest.java](集約内連番と追記の競合/EventStoreSequenceIntegrationTest.java) | コマンド送信からイベント行の確認まで追えます。連番の衝突はイベントを直接追記して再現します。 |
| [セグメントごとの処理位置](セグメントごとの処理位置/) | 購読側は何を再開位置として保存し、担当をどう引き継ぎますか。 | [TokenEntryAndSegmentIntegrationTest.java](セグメントごとの処理位置/TokenEntryAndSegmentIntegrationTest.java) | イベントを配信し、セグメントごとのトークン行・欠番・担当の取得と引き継ぎを観察します。 |

## ユーザの登録・更新・削除と照会

起動補助の `FullyQualifiedBeanNameGenerator` は、下表の `UserCrudApplication` の原典が直接 import しています。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [UserController.java](ユーザの登録・更新・削除と照会/UserController.java) | 登録・更新・削除の HTTP リクエストをコマンドに変え、ゲートウェイに渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserController.java) |
| 2 | [CreateUserRequest.java](ユーザの登録・更新・削除と照会/CreateUserRequest.java) | 登録の HTTP 入力として名前とメールを受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/CreateUserRequest.java) |
| 3 | [UpdateUserRequest.java](ユーザの登録・更新・削除と照会/UpdateUserRequest.java) | 更新の HTTP 入力として変更する名前とメールを受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UpdateUserRequest.java) |
| 4 | [CreateUserCommand.java](ユーザの登録・更新・削除と照会/CreateUserCommand.java) | 新しいユーザの作成を集約に依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/CreateUserCommand.java) |
| 5 | [UpdateUserCommand.java](ユーザの登録・更新・削除と照会/UpdateUserCommand.java) | 対象のユーザ ID を指定し、名前やメールの更新を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UpdateUserCommand.java) |
| 6 | [DeleteUserCommand.java](ユーザの登録・更新・削除と照会/DeleteUserCommand.java) | 対象のユーザ ID を指定し、削除を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/DeleteUserCommand.java) |
| 7 | [UserAggregate.java](ユーザの登録・更新・削除と照会/UserAggregate.java) | コマンドからイベントを起こし、履歴の適用によって ID と削除状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserAggregate.java) |
| 8 | [UserEvent.java](ユーザの登録・更新・削除と照会/UserEvent.java) | 作成・更新・削除のイベントに共通する型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserEvent.java) |
| 9 | [UserCreatedEvent.java](ユーザの登録・更新・削除と照会/UserCreatedEvent.java) | 作成時の ID・名前・メールを記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserCreatedEvent.java) |
| 10 | [UserUpdatedEvent.java](ユーザの登録・更新・削除と照会/UserUpdatedEvent.java) | 更新後の名前とメールを記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserUpdatedEvent.java) |
| 11 | [UserDeletedEvent.java](ユーザの登録・更新・削除と照会/UserDeletedEvent.java) | どのユーザが削除されたかを記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserDeletedEvent.java) |
| 12 | [UserProjection.java](ユーザの登録・更新・削除と照会/UserProjection.java) | 三種類のイベントを購読し、照会用の行を作成・更新・削除します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserProjection.java) |
| 13 | [UserDataModel.java](ユーザの登録・更新・削除と照会/UserDataModel.java) | 照会用にユーザ ID・名前・メールを保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserDataModel.java) |
| 14 | [UserDataModelRepository.java](ユーザの登録・更新・削除と照会/UserDataModelRepository.java) | 照会用の行の保存・取得・削除を JPA に委ねます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserDataModelRepository.java) |
| 15 | [UsersController.java](ユーザの登録・更新・削除と照会/UsersController.java) | HTTP の取得リクエストをクエリに変え、見つかったユーザを返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UsersController.java) |
| 16 | [FindUserQuery.java](ユーザの登録・更新・削除と照会/FindUserQuery.java) | ユーザ ID で照会を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/FindUserQuery.java) |
| 17 | [UserQueryHandler.java](ユーザの登録・更新・削除と照会/UserQueryHandler.java) | ユーザ ID で読み取りモデルを取得します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserQueryHandler.java) |
| 18 | [FindUserQueryResult.java](ユーザの登録・更新・削除と照会/FindUserQueryResult.java) | 読み取りモデルが存在するかどうかを含めて返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/FindUserQueryResult.java) |
| 19 | [UserGetResponse.java](ユーザの登録・更新・削除と照会/UserGetResponse.java) | 照会で見つかった ID と名前を HTTP の応答に載せます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserGetResponse.java) |
| 20 | [NotFoundException.java](ユーザの登録・更新・削除と照会/NotFoundException.java) | 照会結果がない場合に HTTP 404 を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/NotFoundException.java) |
| 21 | [UserCrudApplication.java](ユーザの登録・更新・削除と照会/UserCrudApplication.java) | 書き込みと照会を扱う Spring Boot アプリケーションを起動します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_02/UserCrudApplication.java) |
| 22 | [FullyQualifiedBeanNameGenerator.java](ユーザの登録・更新・削除と照会/FullyQualifiedBeanNameGenerator.java) | 起動時に完全修飾名を使い、同名の部品を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/config/FullyQualifiedBeanNameGenerator.java) |

- 履歴への保存と、照会結果が追いつくまでの待機を確かめます。 [テスト](../src/test/java/org/example/cqrsesbooksamples/chapter02/_02/UserCrudIntegrationTest.java)
- HTTP とコマンド・クエリの接続を確かめます。 [テスト](../src/test/java/org/example/cqrsesbooksamples/chapter02/_02/UserControllersTest.java)
- 起動時の接続と永続化の設定です。 [設定](../src/main/resources/application.properties)
- 全体位置の主キーと集約内連番の一意制約を示します。 [イベントストアの DDL 例](../snippets/domain-event-entry.sql)
- 別のテスト内実装で、連番と競合の扱いを確かめます。 [集約内連番のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/EventStoreSequenceIntegrationTest.java)
- 別のテスト内実装で、セグメントごとの処理位置を確かめます。 [トークンのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter02/_63/TokenEntryAndSegmentIntegrationTest.java)

## 集約とAxonの接続口

独立した書き込み側の例です。コマンドの送り手はテストにあり、HTTP の入口、集約外の購読先、照会の実装はありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [UserAggregateAdapter.java](集約とAxonの接続口/UserAggregateAdapter.java) | コマンドをドメインの判断へ渡し、イベント発行と履歴適用を Axon につなぎます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UserAggregateAdapter.java) |
| 2 | [CreateUserCommand.java](集約とAxonの接続口/CreateUserCommand.java) | 名前とメールを渡してユーザの作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/CreateUserCommand.java) |
| 3 | [UpdateUserCommand.java](集約とAxonの接続口/UpdateUserCommand.java) | 対象ユーザの名前やメールの更新を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UpdateUserCommand.java) |
| 4 | [DeleteUserCommand.java](集約とAxonの接続口/DeleteUserCommand.java) | 対象ユーザの削除を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/DeleteUserCommand.java) |
| 5 | [User.java](集約とAxonの接続口/User.java) | 作成・更新・削除を判断してイベントを返し、履歴から状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/User.java) |
| 6 | [UserEvent.java](集約とAxonの接続口/UserEvent.java) | この集約が判断と復元で使うイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UserEvent.java) |
| 7 | [UserCreatedEvent.java](集約とAxonの接続口/UserCreatedEvent.java) | 最初に適用する事実として ID・名前・メールを記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UserCreatedEvent.java) |
| 8 | [UserUpdatedEvent.java](集約とAxonの接続口/UserUpdatedEvent.java) | 更新で受け入れた名前とメールを記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UserUpdatedEvent.java) |
| 9 | [UserDeletedEvent.java](集約とAxonの接続口/UserDeletedEvent.java) | 削除したユーザの ID を記録し、復元時に削除状態を反映します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_19/UserDeletedEvent.java) |

- Axon のテスト用フィクスチャからコマンドを送り、イベントと復元を確かめます。 [アダプターのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter02/_19/UserAggregateAdapterTest.java)

## 再生中の通知抑止

独立した購読側の例です。テストが登録イベントを直接渡します。イベントを発行する集約と照会の入口はありません。通知の実装は呼び出しを記録するところまでです。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [UserProjection.java](再生中の通知抑止/UserProjection.java) | 登録イベントを受けて行を保存し、通常配信のときだけ歓迎通知を呼びます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_75/UserProjection.java) |
| 2 | [UserRegisteredEvent.java](再生中の通知抑止/UserRegisteredEvent.java) | 投影と歓迎通知が使う登録の事実を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_75/UserRegisteredEvent.java) |
| 3 | [UserReadModel.java](再生中の通知抑止/UserReadModel.java) | 照会側に用意する ID・名前・メールの値です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_75/UserReadModel.java) |
| 4 | [UserReadModelRepository.java](再生中の通知抑止/UserReadModelRepository.java) | 読み取り行の保存・取得を JPA に委ねます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_75/UserReadModelRepository.java) |
| 5 | [NotificationService.java](再生中の通知抑止/NotificationService.java) | 歓迎通知の呼び出しをメモリ上の履歴に残します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_75/NotificationService.java) |

- 再生中も行を保存し、通知は通常配信時だけ記録されることを確かめます。 [再生状態のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter02/_75/ReplayStatusTest.java)

## 通知から分けた投影の再構築

独立した購読側の例です。登録イベントの送り手とリセットの呼び手はテストにあり、業務用の発行元や管理 API、照会の入口はありません。管理サービスにある「削除済み（旧 2.77）」は旧番号の例であることを示す原典の注記です。現存する処理は統合テストから追えます。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [ProjectionManagementService.java](通知から分けた投影の再構築/ProjectionManagementService.java) | 投影のプロセッサを停止・リセット・再開し、通知側の処理位置を保ちます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_76/ProjectionManagementService.java) |
| 2 | [UserProjection.java](通知から分けた投影の再構築/UserProjection.java) | リセット時に行を消去し、登録イベントを再び受けて作り直します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_76/UserProjection.java) |
| 3 | [UserRegisteredEvent.java](通知から分けた投影の再構築/UserRegisteredEvent.java) | 二つのグループが受け取るユーザ登録の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_76/UserRegisteredEvent.java) |
| 4 | [UserReadModel.java](通知から分けた投影の再構築/UserReadModel.java) | 再構築で作り直す ID・名前・メールの行です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_76/UserReadModel.java) |
| 5 | [UserReadModelRepository.java](通知から分けた投影の再構築/UserReadModelRepository.java) | 読み取り行の消去と再生結果の保存を JPA に委ねます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_76/UserReadModelRepository.java) |
| 6 | [UserNotificationHandler.java](通知から分けた投影の再構築/UserNotificationHandler.java) | 別グループで登録イベントを受け、歓迎通知を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_76/UserNotificationHandler.java) |
| 7 | [NotificationService.java](通知から分けた投影の再構築/NotificationService.java) | 歓迎通知の呼び出しをメモリ上の履歴に残します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter02/_76/NotificationService.java) |

- 登録イベントを発行し、投影のリセットで通知が増えないことを確かめます。 [リセット範囲のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter02/_76/ProjectionResetScopeIntegrationTest.java)
- 登録・更新を反映し、リセットで読み取り行を消去します。 [再構築だけを扱う例](../src/main/java/org/example/cqrsesbooksamples/chapter02/_73/UserProjection.java)

## 集約内連番と追記の競合

独立したテスト内実装です。コマンドの送り手、集約、検証用の起動設定がすべてテスト側にあります。集約単位の連番とイベントストア全体の位置を見比べられます。競合の検査は、既存の連番にイベントを直接追記したときの一意制約を観察します。アプリケーションが期待版を明示して渡す Go の例や、投影の購読先・照会の入口はこの実装にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [EventStoreSequenceIntegrationTest.java](集約内連番と追記の競合/EventStoreSequenceIntegrationTest.java) | 作成・更新を送り、イベント行の連番と取得順、既存の連番への追記が拒まれることを確かめます。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/EventStoreSequenceIntegrationTest.java) |
| 2 | [UserCommands.java](集約内連番と追記の競合/UserCommands.java) | 集約へユーザの作成と名前の更新を依頼します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/UserCommands.java) |
| 3 | [UserAggregate.java](集約内連番と追記の競合/UserAggregate.java) | コマンドを受けてイベントを発行し、作成イベントで集約識別子を設定します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/UserAggregate.java) |
| 4 | [UserCreatedEvent.java](集約内連番と追記の競合/UserCreatedEvent.java) | 新しい集約の ID と登録時のユーザ情報を記録します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/UserCreatedEvent.java) |
| 5 | [UserUpdatedEvent.java](集約内連番と追記の競合/UserUpdatedEvent.java) | 更新後のユーザ名を記録します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/UserUpdatedEvent.java) |
| 6 | [OrderEvents.java](集約内連番と追記の競合/OrderEvents.java) | テストがストアに直接発行する注文イベントの型を定義します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/OrderEvents.java) |
| 7 | [Chapter02_17TestApplication.java](集約内連番と追記の競合/Chapter02_17TestApplication.java) | 検証用に集約とイベントストアを起動します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_17/Chapter02_17TestApplication.java) |

## セグメントごとの処理位置

独立したテスト内実装です。イベントはテストが発行し、投影は処理済みのユーザ ID をメモリに記録します。業務用の発行元と照会の入口はありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [TokenEntryAndSegmentIntegrationTest.java](セグメントごとの処理位置/TokenEntryAndSegmentIntegrationTest.java) | 登録イベントの処理後にトークン表を読み、セグメント単位の処理位置や所有の引き継ぎを確かめます。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_63/TokenEntryAndSegmentIntegrationTest.java) |
| 2 | [UserRegisteredEvent.java](セグメントごとの処理位置/UserRegisteredEvent.java) | テストが発行する登録の事実です。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_63/UserRegisteredEvent.java) |
| 3 | [UserProjection.java](セグメントごとの処理位置/UserProjection.java) | イベントを購読し、処理したユーザの ID をメモリに保持します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_63/UserProjection.java) |
| 4 | [Chapter02_63TestApplication.java](セグメントごとの処理位置/Chapter02_63TestApplication.java) | 検証用に投影とトークンストアを起動します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter02/_63/Chapter02_63TestApplication.java) |

## 原典の番号と掲載範囲

各番号の原典は[章のサンプル索引](../README.md)からも開けます。

| 番号 | 掲載 | 扱い |
| --- | --- | --- |
| `_01` | 原典参照 | 集約の骨格です。 |
| `_02` | 掲載 | ユーザの登録・更新・削除と照会。起動時に import する共通型も掲載します。 |
| `_06` | 原典参照 | 作成コマンドの入力だけを扱います。 |
| `_07` | 原典参照 | 作成コマンドと作成イベントに絞った例です。 |
| `_09` | 原典参照 | 集約を作る条件と戻り値を比較する部分例です。 |
| `_13` | 原典参照 | 作成イベントと識別子の復元を取り出した例です。 |
| `_14` | 原典参照 | 集約だけで作成・更新・削除を確かめる例です。 |
| `_17` | 掲載 | 集約内連番と追記の競合。テスト内実装です。 |
| `_19` | 掲載 | 集約と Axon の接続口。 |
| `_21`、`_34` | 原典参照 | 作成の判断と最初の履歴の反映に絞った例です。 |
| `_36`、`_37`、`_39` | 原典参照 | 更新イベントと、判断・反映に必要な状態の違いを比較する例です。 |
| `_45` | 原典参照 | 履歴の適用だけを扱う旧例です。 |
| `_54` | 原典参照 | 注文イベントを集約と投影で使う例です。HTTP から照会までの一式はユーザの例で読めます。 |
| `_55` | 原典参照 | イベント行の一意制約を確かめるテストです。 |
| `_60`、`_61` | 原典参照 | ハンドラの順序と処理グループの分け方に絞った例です。 |
| `_62` | 原典参照 | 処理グループ名の比較例です。 |
| `_63` | 掲載 | セグメントごとの処理位置。テスト内実装です。 |
| `_68` | 原典参照 | 初期セグメント数の設定例です。 |
| `_71`、`_72` | 原典参照 | 氏名の並べ方を変える二つの投影例です。 |
| `_73` | 原典参照 | 投影を消去して作り直す例です。通知のグループも追う場合は掲載したリセット例で読めます。 |
| `_75` | 掲載 | 再生中の通知抑止。 |
| `_76` | 掲載 | 通知から分けた投影の再構築。 |
| `_79`、`_80`、`_81` | 原典参照 | 業務、処理特性、機能の安定性ごとに処理グループを分ける部分例です。 |
