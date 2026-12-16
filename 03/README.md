# 第3章 イベントストアと投影の運用（サンプルからの推定）

Java の全文：[第3章の完成形](完成形/README.md)

## 1. この章の核心

- 【公式】集約読み込みを短くするスナップショットと、読み取りモデルを作り直すためのトークンのリセットは、目的も効く範囲も異なる。
- 【公式】ストリーミングプロセッサはセグメントごとに読み取りの位置を持つ。処理を分割するときは、担当するイベントと再開位置の両方を考える。
- 【公式】投影結果とトークンを同時に確定する。処理の再試行や意図的な再生でも結果が壊れないよう、投影のべき等性と外部通知を別に考える。
- 【公式】履歴に残った旧形式は読み出し時に変換できる。個人情報は別に保管する方法や、暗号文と鍵を分けて持ち、鍵を消去する方法がある。

## 2. 公式サンプルの地図

【公式】投影の運用から読むなら、`_41` のリセット、`_45` の分割、`_68` の失敗時の再開を開く。鍵を消す処理は `_35` の `KeyVault.deleteKey` とテストで追える。

### 再構築のコストと配置

| 単位 | `src/main` の入口 | `src/test` の入口 | 読み取れること |
| --- | --- | --- | --- |
| `_01` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_01/AxonConfig.java)、[`ProductAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter03/_01/ProductAggregate.java) | [`SnapshotIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_01/SnapshotIntegrationTest.java) | イベントの件数を基準にスナップショットを作る。 |
| `_03` | [`ImportantEventSnapshotTriggerDefinition`](src/main/java/org/example/cqrsesbooksamples/chapter03/_03/ImportantEventSnapshotTriggerDefinition.java)、[`ProductAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter03/_03/ProductAggregate.java) | [`CustomSnapshotTriggerIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_03/CustomSnapshotTriggerIntegrationTest.java) | スナップショットを起こす条件をイベントの種類で選ぶ。 |
| `_04` | [`UserProjectionV1`](src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserProjectionV1.java)、[`UserProjectionV2`](src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserProjectionV2.java)、[`UserQueryHandlerV2`](src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserQueryHandlerV2.java) | [`BlueGreenProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_04/BlueGreenProjectionTest.java) | 新旧の投影を並行稼働させ、クエリを新しい側に送る。 |
| `_06` | ― | [`ReplayTuningPropertiesTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_06/ReplayTuningPropertiesTest.java) | 再生負荷に関わるバッチなどの設定。 |
| `_07` | [`OrderProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_07/OrderProjection.java) | [`OrderProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_07/OrderProjectionTest.java) | 注文イベントから表示用の集計を更新する。 |
| `_08/inventory` | [`InventoryProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_08/inventory/InventoryProjection.java) | [`PackageSplitProcessorTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_08/PackageSplitProcessorTest.java) | 在庫側の投影を別パッケージに置く。 |
| `_08/order` | [`OrderProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_08/order/OrderProjection.java) | [`PackageSplitProcessorTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_08/PackageSplitProcessorTest.java) | 注文側の投影を別パッケージに置く。 |
| `_08/support` | [`OrderPlacedEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_08/support/OrderPlacedEvent.java)、[`OrderRepository`](src/main/java/org/example/cqrsesbooksamples/chapter03/_08/support/OrderRepository.java)、[`InventoryRepository`](src/main/java/org/example/cqrsesbooksamples/chapter03/_08/support/InventoryRepository.java) | ― | 分割した投影が使うイベントと保存の口。 |
| `_09` | [`OrderProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_09/OrderProjection.java)、[`InventoryProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_09/InventoryProjection.java)、[`OrderSummaryProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_09/OrderSummaryProjection.java) | [`SameGroupProcessorTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_09/SameGroupProcessorTest.java) | 複数の投影を同じ処理グループにまとめる。 |
| `_10` | [`ProductProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_10/ProductProjection.java) | [`ProductProjectionIdempotencyTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_10/ProductProjectionIdempotencyTest.java) | 同じ商品追加を処理し直せる投影。 |
| `_11` | [`MaintenanceModeConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_11/MaintenanceModeConfig.java) | [`MaintenanceModeTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_11/MaintenanceModeTest.java) | メンテナンス中のコマンドの入口を制御する。 |
| `_12` | [`ProcessorConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_12/ProcessorConfig.java) | [`PooledProcessorRegistrationConfigTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_12/PooledProcessorRegistrationConfigTest.java) | プール型プロセッサを登録する。 |
| `_13` | [`ProcessorScalingService`](src/main/java/org/example/cqrsesbooksamples/chapter03/_13/ProcessorScalingService.java) | [`ProcessorScalingServiceTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_13/ProcessorScalingServiceTest.java) | 分割をプロセッサへ依頼するサービス。 |
| `_14` | [`RebuildRestartService`](src/main/java/org/example/cqrsesbooksamples/chapter03/_14/RebuildRestartService.java)、[`CountingUserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_14/CountingUserProjection.java) | [`RebuildRestartServiceTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_14/RebuildRestartServiceTest.java) | 指定時刻を起点に再構築を再開する。 |
| `_15` | [`ResourceAwareProcessorConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_15/ResourceAwareProcessorConfig.java) | [`WorkerPriorityConfigTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_15/WorkerPriorityConfigTest.java) | ワーカーのスレッド優先度を設定する。 |
| `_16` | [`TieredEventStorageEngine`](src/main/java/org/example/cqrsesbooksamples/chapter03/_16/TieredEventStorageEngine.java)、[`EventArchiver`](src/main/java/org/example/cqrsesbooksamples/chapter03/_16/EventArchiver.java) | [`TieredStorageTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_16/TieredStorageTest.java) | 古い履歴を別の保存先へ移し、読み出しをつなぐ。 |
| `_17` | [`ByteaPostgreSQLDialect`](src/main/java/org/example/cqrsesbooksamples/chapter03/_17/ByteaPostgreSQLDialect.java) | [`ByteaEventStoreIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_17/ByteaEventStoreIntegrationTest.java) | PostgreSQL でイベントのバイト列を扱う方言。 |
| `_20` | ― | [`OidToByteaMigrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_20/OidToByteaMigrationTest.java) | OID 参照で保存したデータを BYTEA に移す。 |

### イベントの形式と個人情報

| 単位 | `src/main` の入口 | `src/test` の入口 | 読み取れること |
| --- | --- | --- | --- |
| `_21` | [`UpcasterConfiguration`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UpcasterConfiguration.java)、[`UserRegisteredEventUpcaster`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventUpcaster.java)、[`UserRegisteredEventV1ToV1_1Upcaster`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventV1ToV1_1Upcaster.java)、[`UserRegisteredEventV1_1ToV2Upcaster`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventV1_1ToV2Upcaster.java) | [`UserRegisteredEventUpcasterTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventUpcasterTest.java) | 旧形式の事実を読み込み時に現在の形式へ変換する。 |
| `_21/v1` | [`UserRegisteredEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/v1/UserRegisteredEvent.java) | ― | 変換元の形式。 |
| `_21/v2` | [`UserRegisteredEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/v2/UserRegisteredEvent.java) | ― | 変換先の形式。 |
| `_21/weakschema/before` | [`UserRegisteredEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/weakschema/before/UserRegisteredEvent.java) | [`WeakSchemaDeserializationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_21/weakschema/WeakSchemaDeserializationTest.java) | 変化に寛容な読み取りで扱う旧データ。 |
| `_21/weakschema/after` | [`UserRegisteredEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_21/weakschema/after/UserRegisteredEvent.java) | [`WeakSchemaDeserializationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_21/weakschema/WeakSchemaDeserializationTest.java) | 追加した項目を含む型で旧データを読む。 |
| `_26` | [`UserRegisteredEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_26/UserRegisteredEvent.java)、[`UserRegisteredEventUpcaster`](src/main/java/org/example/cqrsesbooksamples/chapter03/_26/UserRegisteredEventUpcaster.java) | [`RevisionUpcasterTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_26/RevisionUpcasterTest.java) | リビジョンで変換対象を選ぶ。 |
| `_26/v0` | [`UserRegisteredEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_26/v0/UserRegisteredEvent.java) | ― | リビジョン指定を持たない旧形式。 |
| `_30` | [`UserRegisteredEventUpcasterToV1`](src/main/java/org/example/cqrsesbooksamples/chapter03/_30/UserRegisteredEventUpcasterToV1.java)、[`UserRegisteredEventUpcasterV1ToV2`](src/main/java/org/example/cqrsesbooksamples/chapter03/_30/UserRegisteredEventUpcasterV1ToV2.java) | [`OrderedUpcasterChainTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_30/OrderedUpcasterChainTest.java) | 旧イベントを順に変換するチェーン。 |
| `_32` | [`UserRegisteredEvent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_32/UserRegisteredEvent.java) | [`UserRegisteredEventSerializationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_32/UserRegisteredEventSerializationTest.java) | イベントのシリアライズで見えるフィールド。 |
| `_33` | [`PersonalInformationStore`](src/main/java/org/example/cqrsesbooksamples/chapter03/_33/PersonalInformationStore.java)、[`EncryptionService`](src/main/java/org/example/cqrsesbooksamples/chapter03/_33/EncryptionService.java)、[`UserAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserAggregate.java)、[`UserDataExportController`](src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserDataExportController.java)、[`UserDeletionController`](src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserDeletionController.java) | [`PersonalInfoLifecycleIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_33/PersonalInfoLifecycleIntegrationTest.java) | 個人情報を別管理し、取得・削除・出力を扱う。 |
| `_35` | [`User`](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/User.java)、[`KeyVault`](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/KeyVault.java)、[`UserAggregateAdapter`](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/UserAggregateAdapter.java) | [`CryptographicEraseTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_35/CryptographicEraseTest.java) | 鍵参照と暗号文を記録し、鍵の消去後の読み出しを確かめる。 |
| `_35/serializer` | [`FieldEncryptingSerializer`](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/serializer/FieldEncryptingSerializer.java)、[`InMemoryCryptoEngine`](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/serializer/InMemoryCryptoEngine.java)、[`CryptoConfiguration`](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/serializer/CryptoConfiguration.java) | [`FieldEncryptingSerializerTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_35/serializer/FieldEncryptingSerializerTest.java)、[`SerializerCryptoIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_35/serializer/SerializerCryptoIntegrationTest.java) | 注釈で選んだフィールドをシリアライズ時に暗号化する。 |

### プロセッサの位置と作業分担

| 単位 | `src/main` の入口 | `src/test` の入口 | 読み取れること |
| --- | --- | --- | --- |
| `_37` | [`SubscribingProcessorExample`](src/main/java/org/example/cqrsesbooksamples/chapter03/_37/SubscribingProcessorExample.java) | [`SubscribingProcessorExampleTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_37/SubscribingProcessorExampleTest.java) | イベントの発行側に結び付く購読型の例。 |
| `_38` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_38/AxonConfig.java)、[`EventHandlerGroupComponent`](src/main/java/org/example/cqrsesbooksamples/chapter03/_38/EventHandlerGroupComponent.java) | [`PooledProcessorRegistrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_38/PooledProcessorRegistrationTest.java) | ストリームを読むプール型プロセッサの登録。 |
| `_41` | [`ProjectionAdminController`](src/main/java/org/example/cqrsesbooksamples/chapter03/_41/ProjectionAdminController.java)、[`CountingProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_41/CountingProjection.java) | [`ProjectionAdminControllerTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_41/ProjectionAdminControllerTest.java) | 指定の位置へトークンを戻して投影を再開する。 |
| `_42` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_42/UserProjection.java) | [`ProcessingGroupRenameTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_42/ProcessingGroupRenameTest.java) | 注釈で処理グループを明示し、パッケージ名の既定値を置き換える。 |
| `_43` | ― | [`InitialSegmentCountPropertiesTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_43/InitialSegmentCountPropertiesTest.java) | 初期セグメント数のプロパティを確認する。 |
| `_44` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_44/AxonConfig.java) | [`InitialSegmentCountTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_44/InitialSegmentCountTest.java) | 初期セグメント数をコードで指定する。 |
| `_45` | [`SegmentManagementController`](src/main/java/org/example/cqrsesbooksamples/chapter03/_45/SegmentManagementController.java) | [`SegmentManagementControllerTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_45/SegmentManagementControllerTest.java) | 分割・結合・所有権の解放を依頼する。 |
| `_47` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_47/AxonConfig.java) | [`MaxClaimedSegmentsConfigTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_47/MaxClaimedSegmentsConfigTest.java) | インスタンスが取得できるセグメント数の上限。 |
| `_48` | ― | [`LoadBalancingStrategyIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_48/LoadBalancingStrategyIntegrationTest.java) | Axon Server の負荷分散設定を扱う。 |
| `_50` | ― | [`SegmentOwnershipSqlTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_50/SegmentOwnershipSqlTest.java) | DB に記録されたセグメントの所有者を読み出す。 |
| `_51` | [`SegmentManagementController`](src/main/java/org/example/cqrsesbooksamples/chapter03/_51/SegmentManagementController.java)、[`InstanceSegmentOwnership`](src/main/java/org/example/cqrsesbooksamples/chapter03/_51/InstanceSegmentOwnership.java) | [`BroadcastSegmentManagementTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_51/BroadcastSegmentManagementTest.java)、[`BroadcastSegmentSplitScriptTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_51/BroadcastSegmentSplitScriptTest.java) | 分割や所有者確認を複数の実行先に問い合わせる。 |
| `_55` | ― | [`AdminServiceManifestTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_55/AdminServiceManifestTest.java) | 管理用 Service のマニフェストを確かめる。 |

### 失敗時の進捗と投影の重複

| 単位 | `src/main` の入口 | `src/test` の入口 | 読み取れること |
| --- | --- | --- | --- |
| `_58` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_58/UserProjection.java) | [`UserProjectionErrorTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_58/UserProjectionErrorTest.java) | 投影中に処理が失敗する場合。 |
| `_59` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_59/AxonConfig.java) | [`PropagatingErrorHandlerConfigTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_59/PropagatingErrorHandlerConfigTest.java) | ハンドラの失敗をプロセッサまで伝える設定。 |
| `_60` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_60/AxonConfig.java) | [`RetryingErrorHandlerTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_60/RetryingErrorHandlerTest.java) | 失敗したハンドラの呼び出しを再試行する。 |
| `_61` | [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter03/_61/AxonConfig.java)、[`FlakyUserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_61/FlakyUserProjection.java) | [`DeadLetterQueueIntegrationTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_61/DeadLetterQueueIntegrationTest.java) | 処理できなかったイベントを隔離する。 |
| `_62` | [`DeadLetterQueueController`](src/main/java/org/example/cqrsesbooksamples/chapter03/_62/DeadLetterQueueController.java) | ― | 隔離したイベントを管理操作から扱う。 |
| `_63` | [`UserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_63/UserProjection.java) | [`TokenAndReadModelUpdateTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_63/TokenAndReadModelUpdateTest.java) | 投影結果とトークンを同じトランザクションで更新する。 |
| `_64` | [`NonIdempotentOrderSummaryProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_64/NonIdempotentOrderSummaryProjection.java) | [`NonIdempotentProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_64/NonIdempotentProjectionTest.java) | 同じ注文を再処理すると加算が重なる例。 |
| `_65` | [`IdempotentUserProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_65/IdempotentUserProjection.java) | [`IdempotentUserProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_65/IdempotentUserProjectionTest.java) | 同じキーに同じデータを保存する投影。 |
| `_66` | [`IdempotentOrderSummaryProjection`](src/main/java/org/example/cqrsesbooksamples/chapter03/_66/IdempotentOrderSummaryProjection.java)、[`ProcessedEventRepository`](src/main/java/org/example/cqrsesbooksamples/chapter03/_66/ProcessedEventRepository.java) | [`IdempotentOrderSummaryProjectionTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_66/IdempotentOrderSummaryProjectionTest.java) | 処理済みイベントの記録で二重加算を防ぐ。 |
| `_67` | [`OrderNotificationHandler`](src/main/java/org/example/cqrsesbooksamples/chapter03/_67/OrderNotificationHandler.java) | [`OrderNotificationHandlerTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_67/OrderNotificationHandlerTest.java) | 外部 API にべき等性キーを渡す。 |
| `_68` | ― | [`TokenAdvanceOnSuccessTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_68/TokenAdvanceOnSuccessTest.java) | 失敗したイベントと処理位置の進み方を確認する。 |

### 設定と SQL

| 【公式】参照先 | 読み取れること |
| --- | --- |
| [イベント行・スナップショット・トークン等の定義](src/main/resources/schema.sql)、[テスト用の定義](src/test/resources/schema.sql)、[ストレージ等の設定](src/main/resources/application.yml) | 集約内連番を保持するイベント行と、プロセッサの位置を保持するトークン行が分かれている。PostgreSQL 向けの `domain-event-entry.sql` は[第2章](../02/snippets/domain-event-entry.sql)にある。 |
| [トークンの DDL](snippets/token-entry.sql)、[所有者の照会](snippets/segment-ownership.sql) | トークン行のキーは `(processor_name, segment)`。 `owner` は保有する実行インスタンスを記録する。 |
| [再生時の調整](snippets/replay-tuning.properties)、[初期セグメント数](snippets/initial-segment-count.properties)、[負荷分散](snippets/load-balancing.properties) | バッチ、分割数、実行先への割り当てに関する設定例。 |
| [BYTEA の方言設定](snippets/bytea-dialect.properties)、[ORM のマッピング](snippets/orm.xml)、[OID から BYTEA への移行](snippets/oid-to-bytea.sql) | イベントを入れる列の型と移行を扱う。 |
| [プロセッサの操作](snippets/processor-operations.sh)、[分割の依頼](snippets/broadcast-segment-split.sh)、[所有者の収集](snippets/collect-segment-ownership.sh)、[管理用 Service](snippets/admin-service.yaml) | 管理操作の入口と、複数の実行先を扱う例。 |
| [イベント変換](snippets/event-transformation.java) | Axon Server の履歴そのものを変更する操作例。読み取り時の upcast とは変更する場所が異なる。 |

## 3. Java を読むための最小限

【公式】依存は Axon **4.13.1**。[`build.gradle.kts` の共通設定](../build.gradle.kts#L38-L44) と[この章の追加依存](build.gradle.kts)を参照。

- `@EventHandler` はプロセッサからイベントを受けるメソッド。`@ProcessingGroup` を付けると処理単位の割り当てにそのグループ名を使える。
- ストリーミングプロセッサは `TokenStore` に保存した位置から読む。`resetTokens` は再生開始位置を指定する API で、`_41` では停止、リセット、再起動を管理側が呼ぶ。投影の消去や作り直しも運用手順に含める必要がある。
- `splitSegment` は分割完了を非同期の結果で返す。`_45` の管理 API はその結果で応答を決める。
- `@Revision` を使うとシリアライズ型に版を付与できる。どの版をどの形式に変えるかは upcaster に書く。`_35/serializer` の個人情報に付ける注釈は独自のもの。暗号化と復号は、注釈を読む独自の `FieldEncryptingSerializer` と暗号化エンジンが担う。

## 4. 公式コードを読む

### リセットは対象プロセッサを止めてから行う

【公式】[ProjectionAdminController.java](src/main/java/org/example/cqrsesbooksamples/chapter03/_41/ProjectionAdminController.java#L26-L40)

全文：[ProjectionAdminController.java](完成形/投影を指定位置から再生/ProjectionAdminController.java)

~~~java
    @PostMapping("/reset/{processingGroup}/to-position")
    public ResponseEntity<String> resetProcessorToPosition(
            @PathVariable String processingGroup,
            @RequestParam long position) {
        return config.eventProcessor(processingGroup, StreamingEventProcessor.class)
            .map(processor -> {
                processor.shutDown();
                processor.resetTokens(streamableMessageSource ->
                    GapAwareTrackingToken.newInstance(position, Collections.emptyList()));
                processor.start();
                return ResponseEntity.ok("Processor " + processingGroup +
                    " has been reset to position " + position);
            })
            .orElse(ResponseEntity.notFound().build());
    }
~~~

| 行 | 再生を始める条件 |
| --- | --- |
| 26–31、39 | グループ名を受けてストリーミングプロセッサを引き、見つからなければ404を返す。対象の投影を選んでから操作する。 |
| 32–35 | 停止し、指定の位置と空の欠番リストでトークンを再設定して起動する。位置は `GapAwareTrackingToken` の値であり、集約内の連番や Go の配列添字とは別物。 |
| 36–38 | 応答は、リセットを終えて起動を呼び出したことを示す。投影が追いつくのはプロセッサが再びイベントを処理した後。 |

【独自例】[`Processor.Reset` と `Step`](go/processor.go) は位置と投影を空にし、呼び手の操作で先頭から読み直す。`_41` の管理メソッドに投影テーブルを消去する処理は見当たらない。公式の投影側の初期化は [第2章の `@ResetHandler`](../02/src/main/java/org/example/cqrsesbooksamples/chapter02/_73/UserProjection.java) で追える。

### セグメント分割は指定した担当範囲に対して行う

【公式】[SegmentManagementController.java](src/main/java/org/example/cqrsesbooksamples/chapter03/_45/SegmentManagementController.java#L25-L41)

全文：[SegmentManagementController.java](完成形/セグメントの分割・統合・解放/SegmentManagementController.java)

~~~java
    @PostMapping("/{processingGroup}/split/{segmentId}")
    public CompletableFuture<ResponseEntity<String>> splitSegment(
            @PathVariable String processingGroup,
            @PathVariable int segmentId) {

        return config.eventProcessor(processingGroup, StreamingEventProcessor.class)
            .map(processor -> processor.splitSegment(segmentId)
                .thenApply(success ->
                    success
                        ? ResponseEntity.ok("Segment " + segmentId + " has been split")
                        : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Failed to split segment " + segmentId)
                ))
            .orElse(CompletableFuture.completedFuture(
                ResponseEntity.notFound().build()
            ));
    }
~~~

| 行 | 作業分担への影響 |
| --- | --- |
| 25–30 | プロセッサ名とセグメント番号で、分割する担当範囲を指定する。 |
| 31–37 | 分割はプロセッサが担い、非同期の結果を待って応答する。管理メソッドにはイベントの再配分や位置更新の実装はない。 |
| 38–41 | プロセッサが見つからないときは404を返す。分割に失敗した応答とは区別する。 |

【独自例】[`Processor.Split`](go/processor.go) は全セグメントを倍にし、子に親の位置を引き継がせる。例えば親が次に読む添字が1なら子も1から読む。子が0から読めば、すでに集計した商品の数量を二重に足す。

### 失敗したイベントを再配信し、成功後に次へ進む

【公式】[TokenAdvanceOnSuccessTest.java](src/test/java/org/example/cqrsesbooksamples/chapter03/_68/TokenAdvanceOnSuccessTest.java#L27-L40)

全文：[TokenAdvanceOnSuccessTest.java](完成形/失敗したイベントの再試行/TokenAdvanceOnSuccessTest.java)

~~~java
    @Test
    void 処理が失敗した場合はトークンが進まず同じイベントから再開される() {
        eventGateway.publish(new UserRegisteredEvent("user-1", "John"));

        // 2回失敗したあと、3回目の配信で成功する（同じイベントが再配信されている）
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
            assertThat(projection.processedUserIds()).containsExactly("user-1"));
        assertThat(projection.attempts()).isGreaterThanOrEqualTo(3);

        // 成功してトークンが進んだあとは、同じイベントが再処理されない
        eventGateway.publish(new UserRegisteredEvent("user-2", "Jane"));
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
            assertThat(projection.processedUserIds()).containsExactly("user-1", "user-2"));
    }
~~~

| 行 | 処理位置について検証すること |
| --- | --- |
| 27–34 | 一度発行した `user-1` のイベントが複数回試行され、成功の記録は1件になる。トークンの値を直接比較する代わりに、同じイベントの再配信を観察する。 |
| 36–39 | 次の `user-2` を発行し、成功の記録が2人それぞれ1件になるのを確認する。 |

【独自例】[`Processor.Step`](go/processor.go) と [`TestFailureLeavesTokenAtSameEvent`](go/operations_test.go) では、位置1のイベントが失敗すると個数も位置も変わらず、次も位置1から試す。公式テストのような自動再試行と途中からの成功は扱わず、位置が進まない条件を直接検査する。

### 履歴にある暗号文は鍵がない時点で復号できなくなる

【公式】[KeyVault.java](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/KeyVault.java#L58-L79)

全文：[KeyVault.java](完成形/個人情報の暗号化と鍵の消去/KeyVault.java)

~~~java
    public static String decrypt(String keyReference, String encoded) {
        SecretKey key = requireKey(keyReference);
        try {
            byte[] combined = Base64.getDecoder().decode(encoded);
            byte[] iv = new byte[IV_LENGTH_BYTES];
            System.arraycopy(combined, 0, iv, 0, IV_LENGTH_BYTES);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] plain = cipher.doFinal(combined, IV_LENGTH_BYTES, combined.length - IV_LENGTH_BYTES);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("復号に失敗しました", e);
        }
    }

    private static SecretKey requireKey(String keyReference) {
        SecretKey key = KEYS.get(keyReference);
        if (key == null) {
            throw new IllegalStateException("鍵が存在しません: " + keyReference);
        }
        return key;
    }
~~~

| 行 | 履歴を残したまま読める範囲を変える処理 |
| --- | --- |
| 58–59、73–79 | 最初に鍵を参照する。[`deleteKey`](src/main/java/org/example/cqrsesbooksamples/chapter03/_35/KeyVault.java#L37-L39) が鍵を取り除くとここで失敗し、保存された暗号文の中身に進めない。 |
| 60–67 | 鍵があれば、保存値をデコードし、保存時に付けた IV と暗号文を使って平文を得る。 |
| 68–71 | 暗号処理などの失敗を読み出しエラーとして扱う。 |

【独自例】[`Vault.ReadName` と `Erase`](go/crypto.go) が復号と鍵消去に対応する。イベントは削除せず、同じ暗号文を渡した際の戻り値が名前から `ErrKeyMissing` に変わることを [テスト](go/operations_test.go) で確かめる。

## 5. 実際の値で追う

### セグメントを分けても処理済みの位置を引き継ぐ

【独自例】位置は「次に読む配列の添字」。イベントを `(商品ID, 入荷数)` で表す。1セグメントでは全商品、2セグメントでは商品IDの最下位ビットが0または1のものを担当する。

| 手順 | 【公式】読むメソッドやテスト | 【独自例】Go の操作と値 |
| --- | --- | --- |
| 最初の分を処理 | `_63` の `UserProjection.on` とトークンのテスト | `Append((2, 5))`、`Step(0)` で商品2は5個、位置は `[1]`。 |
| 分割 | `_45` の `SegmentManagementController.splitSegment` | `Split()` は親の位置を子へ渡し、`[1, 1]` になる。 |
| 続きから読む | `_63` の `TokenAndReadModelUpdateTest` | `(3, 4)`、`(2, 1)` を追記。 `Step(1)` は商品3を、`Step(0)` は商品2を処理し、担当外の行でも位置を進める。両方が末尾を読むと数量は6と4、位置は `[3, 3]`。 |
| 作り直す | `_41` の `ProjectionAdminController.resetProcessorToPosition` | `Reset()` で位置を `[0, 0]` に戻し、投影も空にする。両セグメントが末尾まで読むと数量は再び6と4。 |
| 失敗した行で止まる | `_68` の `TokenAdvanceOnSuccessTest` | 別の列 `[(2, 5), (2, -1), (2, 4)]` では、`Step(0)` が2件目で `ErrQuantity`。位置は `[1]`、数量は5。再実行も2件目から。 |

### 鍵を消すと、履歴は残っても個人情報は読めなくなる

| 手順 | 【公式】`_35` のメソッド | 【独自例】Go の操作と値 |
| --- | --- | --- |
| 記録 | `User.create` が `KeyVault.encrypt` を使って暗号文をイベントに入れる | `Register("s-1", "アオ")` で主体 ID と暗号文を持つ `Registered` を得る。 `ReadName` は「アオ」を返す。 |
| 鍵を消去 | `KeyVault.deleteKey` | `Erase("s-1")` が鍵を取り除く。イベントにある `s-1` と暗号文は残る。 |
| 読み直す | `KeyVault.decrypt` の鍵取得と `CryptographicEraseTest` | `ReadName` は `ErrKeyMissing`。別の鍵を持つ `s-2` の名前は読める。 |

### 何を残して、どこから作り直すか

【公式】スナップショットは集約の復元を短くする。`_01` はイベント件数でスナップショットを作る条件を決める。投影を一から作る場合は表示用の全履歴が必要なので、スナップショットを作っても投影の読み直し位置は変わらない。`_04` のように別の投影を並べて作れば、既存の投影を読ませながら移行できる。 [スナップショットの設定](src/main/java/org/example/cqrsesbooksamples/chapter03/_01/AxonConfig.java)、[新旧投影のテスト](src/test/java/org/example/cqrsesbooksamples/chapter03/_04/BlueGreenProjectionTest.java)

【公式】旧形式のイベントを今のコードで読めるようにする処理が upcast。`_30` の V1→V2 は型名とリビジョン1を条件に選び、ペイロードをそのまま渡してリビジョン2を付ける。モデルに新しい項目が必要なら、その値を履歴から導けるかも変換の設計に含める。 [`canUpcast` と `doUpcast`](src/main/java/org/example/cqrsesbooksamples/chapter03/_30/UserRegisteredEventUpcasterV1ToV2.java#L18-L31)

### 処理位置と読み取り結果を一緒に確定する

【公式】`_63` のテストは、処理後に読み取り行があり、トークンも進むことを待って確かめる。この検査は成功時の両方の結果を観察する。永続化する場合は、位置だけ進んで行が失われる事故を防ぐため、読み取りモデルとトークンを同じトランザクションに含める。 [`TokenAndReadModelUpdateTest`](src/test/java/org/example/cqrsesbooksamples/chapter03/_63/TokenAndReadModelUpdateTest.java#L33-L47)

【公式】投影が加算型の場合は、再配信の扱いが結果を変える。`_66` はイベント ID の記録で同じイベントの二重加算を防ぐ。処理不能な事実を何度試しても進まない場合は、`_61` のように処理できなかったものを隔離して扱う設計がある。 [べき等の加算](src/main/java/org/example/cqrsesbooksamples/chapter03/_66/IdempotentOrderSummaryProjection.java)、[隔離の検査](src/test/java/org/example/cqrsesbooksamples/chapter03/_61/DeadLetterQueueIntegrationTest.java)

## 6. Axon の自動処理と Go の明示処理の対応表

| 【公式】Axon が設定に従って行う処理 | 【独自例】Go が明示する処理 |
| --- | --- |
| ストリームから読み、セグメントに担当するイベントを割り当てる | `Step(segment)` が `ProductID` のビットと担当番号を比べる |
| プロセッサのトランザクション内で投影を処理し、同じトランザクションで位置を更新する構成 | `Step` が処理の成否を先に決め、成功時に数量と位置を更新する |
| リセット API で記録位置を変え、プロセッサを再始動できる | `Reset` が先頭位置と空の投影を用意し、呼び手が `Step` で再生する |
| 登録したシリアライザーを呼び出す。個人情報の扱いは実装が持つ | `Register` と `ReadName` が暗号化と復号の入口になり、`Erase` が鍵を取り除く |

## 7. Go 実装の解説

【独自例】[`Processor`](go/processor.go) は商品ごとの加算を例にする。同じ入荷の二重計上が数字に出るため、分割時の位置の引き継ぎと再構築前の投影消去を検査できる。位置を進める条件は、担当外の行を読み飛ばしたか、担当する行の処理が成功したかのどちらか。[`TestSplitAndReplay` と `TestFailureLeavesTokenAtSameEvent`](go/operations_test.go)

【独自例】[`Vault`](go/crypto.go) は主体ごとに鍵を持つ。 `Registered` には復号に必要な nonce と暗号文の連結、および平文の主体 ID が残る。鍵のない状態と、暗号文を読める状態の違いを一つのテストで検査する。[`TestErasingOneKeyLeavesHistoryAndOtherSubjectReadable`](go/operations_test.go)

## 8. 動かし方

リポジトリのルートで実行する。

~~~bash
go test ./03/...
~~~

## 9. 失敗例と試す問い

- 【独自例】処理前に位置を進めるよう書き換えると、失敗後の再実行で次のイベントを処理してしまう。 `TestFailureLeavesTokenAtSameEvent` は位置と数量の両方でこれを検出する。
- 【独自例】`TestErasingOneKeyLeavesHistoryAndOtherSubjectReadable` は鍵を消した後の復号エラーと、他の主体の読み出しに影響がないことを確かめる。

1. `Split` で子の位置を最初の0に戻すと、商品2または3の数量に何が起きるか。奇数の商品を分割前にも入荷して試す。
2. `Reset` で投影の消去を省いた場合、商品2の数量はいくつになるか。
3. 投影が名前の平文をコピーしていたら、鍵を消したときに何が残るか。鍵と一緒にどの保存先の扱いを決める必要があるか。

## 10. 簡略化と限界

【独自例】`Processor` は単一実行者で動き、停止中に全セグメントを倍にする模型。永続トークン、DB トランザクション、個々のセグメントの結合や所有権の移転、欠番を扱うトークンは省いた。実運用では、クラッシュの後もリードモデルと位置の整合性が保てる永続化と、再試行や隔離の方針が要る。加算する投影を既存の状態に重ねて再生するなら、処理済み ID の記録などで二重計上を防ぐ。

【独自例】`Vault` はメモリの鍵参照を外す。テストの乱数は固定しており、運用で同じ乱数を使うと暗号化の安全性が損なわれる。実運用では安全な乱数と鍵管理を用い、鍵の複製・バックアップ・メモリ上の残存、平文の投影やログ、平文の主体 ID による再識別を扱う必要がある。Go のマップから消す操作はメモリの消去や個人情報の完全な消去を保証しない。

## 11. 抜けの点検

| 範囲 | 単位 | 扱い |
| --- | --- | --- |
| `src/main` | `_01`、`_03`、`_04`、`_07`、`_08/inventory`、`_08/order`、`_08/support`、`_09`、`_10`、`_11`、`_12`、`_13`、`_14`、`_15`、`_16`、`_17` | 第2節の再構築のコストと配置 |
| `src/main` | `_21`、`_21/v1`、`_21/v2`、`_21/weakschema/before`、`_21/weakschema/after`、`_26`、`_26/v0`、`_30`、`_32`、`_33`、`_35`、`_35/serializer` | 第2節のイベントの形式と個人情報 |
| `src/main` | `_37`、`_38`、`_41`、`_42`、`_44`、`_45`、`_47`、`_51` | 第2節のプロセッサの位置と作業分担 |
| `src/main` | `_58`、`_59`、`_60`、`_61`、`_62`、`_63`、`_64`、`_65`、`_66`、`_67` | 第2節の失敗時の進捗と投影の重複 |
| `src/test` | `_01`、`_03`、`_04`、`_06`、`_07`、`_08`、`_09`、`_10`、`_11`、`_12`、`_13`、`_14`、`_15`、`_16`、`_17`、`_20` | 第2節の再構築のコストと配置 |
| `src/test` | `_21`、`_21/weakschema`、`_26`、`_30`、`_32`、`_33`、`_35`、`_35/serializer` | 第2節のイベントの形式と個人情報 |
| `src/test` | `_37`、`_38`、`_41`、`_42`、`_43`、`_44`、`_45`、`_47`、`_48`、`_50`、`_51`、`_55` | 第2節のプロセッサの位置と作業分担 |
| `src/test` | `_58`、`_59`、`_60`、`_61`、`_63`、`_64`、`_65`、`_66`、`_67`、`_68` | 第2節の失敗時の進捗と投影の重複 |
| リソース | `src/main/resources`、`src/test/resources`、`snippets` | 第2節の設定と SQL |

第4節は `_35`、`_41`、`_45`、`_68` を原文から読み、第5節は `_01`、`_04`、`_30`、`_61`、`_63`、`_66` も扱う。Go で具体化した範囲は `_35`、`_41`、`_45`、`_63`、`_68` のうち、処理位置と鍵の有無によって結果が変わる部分。保存先の移行、分散所有権、負荷調整は稼働中の構成に依存するため地図の参照に留めた。スナップショット、upcast、個人情報の別管理、再試行や隔離、シリアライザーとの統合は別の仕組みを必要とするため公式コードで扱う。
