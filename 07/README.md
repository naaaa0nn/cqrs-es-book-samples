# 第7章の公式サンプルを Go で読む

## 1. この章の核心【公式】

- [第6章](../06/README.md)の照会は、受付・完了・拒否から結果を返す。第7章には、カード承認や振込依頼の途中経過を見せ、支払いをまたいで散らばる事実を追跡する例がある。[PaymentProcessStatusProjection.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatusProjection.java)、[PaymentProcessTrackingProjection.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_09/PaymentProcessTrackingProjection.java)。
- 一つの集約のイベント列を読むには集約 ID を使う。別々の発信元をまたぐ調査には、メッセージに伝搬した相関用の `processId` を使う。[AxonConfiguration.processIdCorrelationDataProvider](src/main/java/org/example/cqrsesbooksamples/chapter07/_08/AxonConfiguration.java)、[PaymentProcessEventStoreQuery](src/main/java/org/example/cqrsesbooksamples/chapter07/_13/PaymentProcessEventStoreQuery.java)。
- サーガは次の操作を決め、投影は見せる値を作る。次の操作を一つのサーガに集める例と、手段ごとにイベントハンドラへ分ける例を比較できる。[PaymentProcessSaga.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_14/PaymentProcessSaga.java)、[CreditPaymentHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_15/CreditPaymentHandler.java)、[PaymentNotificationHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_15/PaymentNotificationHandler.java)。
- 注文から支払いを起動する契約には、注文側のイベントを購読する例、支払い側の API を呼ぶ例、支払い依頼のメッセージを受ける例がある。契約の置き場所によって、片方の変更がもう片方へ伝わる範囲が変わる。[PaymentEventHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_18/PaymentEventHandler.java)、[PaymentController.createPayment](src/main/java/org/example/cqrsesbooksamples/chapter07/_19/PaymentController.java)、[PaymentMessageListener.handlePaymentRequest](src/main/java/org/example/cqrsesbooksamples/chapter07/_20/PaymentMessageListener.java)。

ここで扱う範囲はリポジトリの公式サンプルである。書籍本文の記述は未確認。

## 2. 公式サンプルの地図【公式】

`_07` と `_18` など、ソースに「削除済み」と注記がある例も、このリポジトリに残っている実装として読める。

| パッケージ | `src/main` の入口と論点 | `src/test` の入口 |
|---|---|---|
| 直下 | [PooledProcessorDefaultConfig](src/main/java/org/example/cqrsesbooksamples/chapter07/PooledProcessorDefaultConfig.java) がイベント処理方式を設定 | — |
| `_01` | [PaymentProcessStatusProjection.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatusProjection.java) がペイロードの支払い ID から現在状態を更新し、[PaymentProcessStatusController.getStatus](src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatusController.java) が返す | [PayloadTrackingIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_01/PayloadTrackingIntegrationTest.java) |
| `_04` | テストでメタデータの伝搬を接続。コマンド送信元は `_05`、集約側の関連例は `_06`・`_07` | [MetadataPropagationIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_04/MetadataPropagationIntegrationTest.java) |
| `_05` | [PaymentsController.post](src/main/java/org/example/cqrsesbooksamples/chapter07/_05/PaymentsController.java) が採番し、ペイロードとメタデータに同じ ID を付ける | `_04` の [MetadataPropagationIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_04/MetadataPropagationIntegrationTest.java) |
| `_06` | [PaymentProcessAggregateAdapter の開始コンストラクタ](src/main/java/org/example/cqrsesbooksamples/chapter07/_06/PaymentProcessAggregateAdapter.java) が `apply(event, MetaData.with(...))` で相関キーを付ける | [MetadataAttachingAggregateTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_06/MetadataAttachingAggregateTest.java) |
| `_07` | [PaymentProcessAggregateAdapter の開始コンストラクタ](src/main/java/org/example/cqrsesbooksamples/chapter07/_07/PaymentProcessAggregateAdapter.java) が受け取ったメタデータを明示的に引き継ぐ | [MetadataPropagatingAggregateTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_07/MetadataPropagatingAggregateTest.java) |
| `_08` | [AxonConfiguration.processIdCorrelationDataProvider](src/main/java/org/example/cqrsesbooksamples/chapter07/_08/AxonConfiguration.java) が `processId` とメッセージ起点の相関情報を引き継ぐ設定を作る | [AxonConfigurationTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_08/AxonConfigurationTest.java) |
| `_09` | [PaymentProcessTrackingProjection.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_09/PaymentProcessTrackingProjection.java) がイベント型ごとに状態を決め、ID と時刻も記録する | — |
| `_10` | [PaymentProcessTrackingProjection.onPaymentEvent](src/main/java/org/example/cqrsesbooksamples/chapter07/_10/PaymentProcessTrackingProjection.java) が汎用ハンドラで相関キー付きイベントを処理する | [GenericTrackingProjectionTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_10/GenericTrackingProjectionTest.java) |
| `_11` | [PaymentProcessMetaDataHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_11/PaymentProcessMetaDataHandler.java) がメタデータ全体を受け取る | [PaymentProcessMetaDataHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_11/PaymentProcessMetaDataHandlerTest.java) |
| `_12` | [PaymentProcessStatusHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_12/PaymentProcessStatusHandler.java) がメタデータから特定のキーを受け取る | [PaymentProcessStatusHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_12/PaymentProcessStatusHandlerTest.java) |
| `_13` | [PaymentProcessEventStoreQuery.getEventsForAggregate / getEventsWithMetadata](src/main/java/org/example/cqrsesbooksamples/chapter07/_13/PaymentProcessEventStoreQuery.java) が単一集約の列と全体からの絞り込みを比較 | [EventStoreQueryIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_13/EventStoreQueryIntegrationTest.java) |
| `_14` | [PaymentProcessSaga.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_14/PaymentProcessSaga.java) が開始・承認・拒否・完了・通知を受けて進行する | [PaymentProcessSagaTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_14/PaymentProcessSagaTest.java) |
| `_15` | [CreditPaymentHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_15/CreditPaymentHandler.java)、[BankTransferHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_15/BankTransferHandler.java)、[PaymentNotificationHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_15/PaymentNotificationHandler.java) が進行の判断を分担する | [ChoreographyHandlersTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_15/ChoreographyHandlersTest.java) |
| `_16` | [PaymentService.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_16/PaymentService.java) が注文の作成と取消に応じる | [PaymentServiceTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_16/PaymentServiceTest.java) |
| `_17` | [OrderPaymentService.processPayment](src/main/java/org/example/cqrsesbooksamples/chapter07/_17/OrderPaymentService.java) が [PaymentClient](src/main/java/org/example/cqrsesbooksamples/chapter07/_17/PaymentClient.java) を介して支払いを依頼する | [OrderPaymentServiceTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_17/OrderPaymentServiceTest.java) |
| `_18` | [PaymentEventHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter07/_18/PaymentEventHandler.java) で支払い側が注文のイベント型を参照 | [PaymentEventHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_18/PaymentEventHandlerTest.java) |
| `_19` | [PaymentController.createPayment](src/main/java/org/example/cqrsesbooksamples/chapter07/_19/PaymentController.java) が支払い API の入出力契約を持つ | [PaymentControllerTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_19/PaymentControllerTest.java) |
| `_20` | [OrderService.requestPayment](src/main/java/org/example/cqrsesbooksamples/chapter07/_20/OrderService.java) → [PaymentRequestMessage](src/main/java/org/example/cqrsesbooksamples/chapter07/_20/PaymentRequestMessage.java) → [PaymentMessageListener.handlePaymentRequest](src/main/java/org/example/cqrsesbooksamples/chapter07/_20/PaymentMessageListener.java) で、依頼のメッセージを境界にする | [MessageBrokerContractIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter07/_20/MessageBrokerContractIntegrationTest.java) |
| `support` | [StartPaymentCommand](src/main/java/org/example/cqrsesbooksamples/chapter07/support/StartPaymentCommand.java)、[PaymentProcessId](src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentProcessId.java)、[AccountQueryHandler](src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountQueryHandler.java) など、複数例で使う型と口座照会 | 対応する各パッケージのテストから参照 |

## 3. Java を読むための最小限【公式】

[ルートの Gradle 設定](../build.gradle.kts)で Axon `4.13.1` を指定している。

| 注釈・API | 読むときに見ること |
|---|---|
| `EventMessage<T>` | `getPayloadType`、`getIdentifier`、`getTimestamp`、`getMetaData` から事実の型、メッセージの識別子、時刻、付帯情報を取得できる。 |
| `MetaData.with`、`@MetaDataValue` | メタデータを明示的に設定できる。`@MetaDataValue("processId")` を付けた引数には対象キーが渡る。`_12` の例ではキーが欠けると `null` になりうる。 |
| `SimpleCorrelationDataProvider` | 設定したキーを、処理中の入力メッセージから、その処理中に生成する後続メッセージに引き継ぐ。境界の外で別途生成するメッセージにも必要なら、送り手で相関を渡す。 |
| `@EventHandler` | Axon がイベントを対応するハンドラに届ける。現在状態を更新するか、コマンドを送るかは各ハンドラのコードが決める。 |
| `EventStore.readEvents / openStream` | 前者は一つの集約の列。後者を使った例は、全体を読み `processId` が一致する事実を抽出する。 |
| `@StartSaga`、`@SagaEventHandler`、`SagaLifecycle.end()` | Axon がサーガを作成し、イベントの `paymentProcessId` で関連づけて配送し、終了を扱う。サーガの関連づけには、この例ではペイロードのプロパティを使う。 |

## 4. 実際の値で追う

### 集約の外で起きた決済と通知を同じ支払いへ結び付ける【独自例】

`paymentProcessId = "pay-7"` のカード支払いを、`10:00:00Z` から1秒ずつ進める。時刻はメッセージに載せておく。公式欄は別パッケージにある比較例を並べている。

| 時刻・イベント ID | 【公式】対応する事実と処理 | 【独自例】Go のメッセージと `Saga.On` の指示 |
|---|---|---|
| `10:00:00Z / e-1` | `PaymentProcessAcceptedEvent` → `PaymentProcessSaga.on` | `AggregateID=pay-7`、`Correlation=pay-7`。`ExecuteCreditPayment` を返す |
| `10:00:01Z / e-2` | `CreditAcceptedEvent` → `PaymentProcessSaga.on` | `AggregateID` なし、`Correlation=pay-7`。`CompletePayment` を返す |
| `10:00:02Z / e-3` | `PaymentProcessCompletedEvent` → `PaymentProcessSaga.on` | `AggregateID=pay-7`、`Correlation=pay-7`。`NotifyCompletion` を返す |
| `10:00:03Z / e-4` | `NotificationPaymentExecutionSentEvent` → `SagaLifecycle.end()` | `AggregateID` なし、`Correlation=pay-7`。サーガを終了 |

メッセージのペイロードに相当する `Payment` には全件 `pay-7` が入る。振込を選ぶと公式サーガは振込依頼コマンドを送る。この `_14` のサーガに着金検出を受けるハンドラは見当たらず、着金から完了までを読むなら第6章の `BankTransferCompleteHandler.on` を参照できる。

| 【公式】対応する照会 | 【独自例】呼び出し | 【独自例】`pay-7` に対する値 |
|---|---|---|
| `getEventsForAggregate` | `ReadAggregate` | `[e-1, e-3]` |
| `getEventsWithMetadata` | `ScanProcess` | `[e-1, e-2, e-3, e-4]` |
| `onPaymentEvent` と照会モデル | `Tracker.CatchUp` → `Tracker.Get` | 最初の処理位置では `Accepted` と `[e-1]`。追いつくと `Completed` と `[e-1, e-2, e-3, e-4]` |

## 5. Axon の自動処理と Go の明示処理の対応表

| 【公式】Axon が担当 | 【独自例】Go で見える箇所 |
|---|---|
| 相関プロバイダの設定に沿ってメタデータを伝搬 | `Message.Correlation` を入力として渡す。`Saga.On` が返すコマンドにもその値をコピーする |
| 集約 ID から集約のイベント列を取り出す | `EventLog.ReadAggregate` が `AggregateID` を見る |
| イベントをプロセッサで投影へ届ける | `Tracker.CatchUp` が自分のカーソルから読み、`Consume` が `Correlation` 別の表示と履歴を作る |
| 関連プロパティでサーガへ配送 | `Saga.On` が `Message.Payment` で進行中の状態を探し、次のコマンドを返す |

集約はコマンドの宛先となり、自身の状態に対して受付や完了を判断する。サーガは決済サービスや通知などの結果を受け、次の依頼先を決める。投影には次の依頼を行う責務がないので、保存済みのログだけから作り直せる。

## 6. Go 実装の解説【独自例】

[記録と追跡](go/tracking.go)では、メッセージの集約 ID、ペイロードの支払い ID、相関 ID を別々に持つ。時刻は保存済みの `OccurredAt` を使うため、投影を再生しても履歴の時刻が変わらない。

`Tracker` は同じ `EventID` を二度数えず、通知済みの事実は履歴に足しても表示の `Completed` を保つ。【公式】`_10` の汎用投影は未対応の型を `UNKNOWN` にするため、ここは独自例の選択である。

[サーガ](go/saga.go)は稼働時のイベントを受けてコマンドを返す。[テスト](go/tracking_test.go)はコマンドを受け取ったあとに対応する事実を入力し、再投影ではログだけを渡す。公式 `_15` のようにハンドラを分けると各担当は対応イベントだけを見ればよく、フロー全体を追うには複数のファイルを読む。

## 7. 動かし方【独自例】

リポジトリのルートで実行する。

```bash
go test ./07/... -v
go vet ./07/...
```

## 8. 失敗例と試す問い【独自例】

`TestMissingCorrelationLeavesGap` は `e-2` の相関 ID を欠く例を作る。ペイロードの支払い ID はあるのでサーガは完了コマンドを作るが、相関 ID を使う照会と追跡投影には承認が現れない。

1. `e-2` に相関 ID を戻すと、`ScanProcess` と `ReadAggregate` のどちらに承認が加わるか。
2. `Consume` の重複検査を外すと、`TestTraceAcrossAggregateBoundary` でカード承認を再配信した後に何が起きるか。
3. `NewTracker` で投影を作り直すテストに `Saga.On` も加えると、再び発行されるコマンドはどれか。

## 9. 簡略化と限界【独自例】

ログ、投影、サーガは単一ワーカーのメモリに置く。支払い集約の受付・完了と外部サービスの結果はテストが投入する。HTTP・Kafka の契約例は公式コードで読む。`ReadAggregate` も `ScanProcess` も Go 版では全体を走査し、返る事実の範囲の違いだけを示す。

本番では照会頻度に応じた索引や投影、カーソルと投影の永続化、サーガの状態と後続コマンドの配送保証が必要になる。終了済みの支払いの記録をどれだけ保持するかは、再配信が起こりうる期間に合わせて決める。外部システムに相関 ID を渡せるか、コマンドを再実行しても決済や通知が重複しないかは、連携先との契約で決まる。

## 10. 抜けの点検【公式】

| 範囲 | 確認したディレクトリと扱い |
|---|---|
| `src/main/java` の章パッケージ | 直下、`_01`、`_05`、`_06`、`_07`、`_08`、`_09`、`_10`、`_11`、`_12`、`_13`、`_14`、`_15`、`_16`、`_17`、`_18`、`_19`、`_20`、`support` を第2節で扱った。注文との連携は地図で比較し、第4節の具体例は支払いの途中経過に絞った。 |
| `src/test/java` の章パッケージ | `_01`、`_04`、`_06`、`_07`、`_08`、`_10`、`_11`、`_12`、`_13`、`_14`、`_15`、`_16`、`_17`、`_18`、`_19`、`_20` を第2節で扱った。 |
| `src/main/resources` と `META-INF/spring` | 起動時のプロセッサなどの設定。相関とサーガの説明では個別設定の解説を省いた。 |
