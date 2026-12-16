# 第8章のサンプルを Go で読む

Java の全文：[第8章の完成形](完成形/README.md)

決済・出荷の結果が別々に届く注文処理では、届いた事実から次の依頼を決める。Go の模型では、期限前に支払われた場合と、期限処理後に支払結果が届いた場合を比較する。

## 1. この章の核心 【公式】

- 在庫集約は増減の可否を判断し、確定した増減をイベントで状態に反映する。
- ポリシーは事実を受けて次のコマンドを送る。複数の結果を待つサーガは、注文IDで関連づけ、支払済みかを覚える。
- 期限切れなら注文取消、決済失敗なら在庫解放と通知を指示する。
- 決済アダプタは依頼を外部形式に翻訳し、注文サマリは事実から照会用の列を更新する。

[在庫集約の判断と反映の全文](完成形/在庫集約の判断と反映/)と、[外部決済への翻訳の全文](完成形/外部決済への翻訳/)を読めます。

## 2. 公式サンプルの地図 【公式】

| 単位 | 主な実装 | 主なテスト |
| --- | --- | --- |
| `_01` | [ProductInventoryAggregate.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_01/ProductInventoryAggregate.java#L19-L54) の `handle` と `on` が在庫の判断と反映を分ける。 | [ProductInventoryAggregateTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_01/ProductInventoryAggregateTest.java) が負数拒否と履歴からの残数を検査する。 |
| `_05` | 第3章の [UserRegisteredEventUpcaster.java](../03/src/main/java/org/example/cqrsesbooksamples/chapter03/_26/UserRegisteredEventUpcaster.java) が保存済みの旧イベントを読み替える。 | [UserRegisteredEventUpcasterTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_05/UserRegisteredEventUpcasterTest.java) が旧イベントを新しいリビジョンへ変換する。 |
| `_07` | [OrderFulfillmentPolicy.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_07/OrderFulfillmentPolicy.java) の `on` が支払済みから出荷開始、在庫確保から通知を指示する。 | [OrderFulfillmentPolicyTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_07/OrderFulfillmentPolicyTest.java) が出荷指示を、[PaymentProcessCreditPaymentHandlerTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_07/PaymentProcessCreditPaymentHandlerTest.java) が銀行振込をカード処理に流さないことを検査する。 |
| `_09` | [OrderFulfillmentPolicy.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_09/OrderFulfillmentPolicy.java) の `on` が `batchId` をコマンドに引き継ぐ。 | [MetadataPropagationPolicyTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_09/MetadataPropagationPolicyTest.java) が引き継いだ値を検査する。 |
| `_11` | [OrderProcessSaga.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_11/OrderProcessSaga.java#L31-L64) の `on` 群が作成、支払結果、期限、出荷を処理する。 | [OrderProcessSagaTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_11/OrderProcessSagaTest.java) が30分の境界、支払後の継続、補償を検査する。 |
| `_15` | [OrderSummaryProjection.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryProjection.java#L14-L33) の `on` 群が金額・支払済み・出荷状態を更新する。 | [OrderSummaryProjectionTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryProjectionTest.java) と [OrderSummaryPersistenceTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryPersistenceTest.java) が投影と永続化を検査する。 |
| `_18` | [PaymentServiceAdapter.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentServiceAdapter.java#L17-L25) の `handle` が `PaymentRequest` に変換し、決済を呼ぶ。 | [PaymentServiceAdapterTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentServiceAdapterTest.java) が注文参照と金額を検査する。 |
| `_19` | [PaymentGateway.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentGateway.java) の `processPayment` が外部APIを呼ぶ。 | [PaymentGatewayIntegrationTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_19/PaymentGatewayIntegrationTest.java) が正常応答・接続エラー・タイムアウトをモックで検査する。 |
| `_21` | [OrderFlowPolicy.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderFlowPolicy.java) の `on` 群が注文を進め、[OrderProjection.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderProjection.java) の `handle` が状態を照会する。[AxonConfig.java](src/main/java/org/example/cqrsesbooksamples/chapter08/_21/AxonConfig.java) がデッドレターキューを設定する。 | [OrderProcessIntegrationTest.java](src/test/java/org/example/cqrsesbooksamples/chapter08/_21/OrderProcessIntegrationTest.java) が完了・非同期の進行・失敗隔離を検査する。 |
| 章直下・リソース | [PooledProcessorDefaultConfig.java](src/main/java/org/example/cqrsesbooksamples/chapter08/PooledProcessorDefaultConfig.java) が既定の処理方式を設定し、[org.springframework.boot.autoconfigure.AutoConfiguration.imports](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports) が取り込む。[application.properties](src/main/resources/application.properties) がシリアライザを指定する。 | 各結合テストに起動設定が付く。 |

## 3. Java を読むための最小限 【公式】

[共通ビルド設定](../build.gradle.kts) の Axon Framework は `4.13.1`。

| 注釈・API | Axon の処理 |
| --- | --- |
| `@CommandHandler` / `@EventSourcingHandler` | 前者でコマンドを受け、後者で `AggregateLifecycle.apply` に渡された新規イベントや保存済み履歴を集約に反映する。 |
| `@EventHandler` / `@QueryHandler` | イベント処理側と照会側が、それぞれ型に対応するハンドラを呼ぶ。 |
| `@StartSaga` / `@SagaEventHandler` | サーガを作り、関連値 `orderId` で後続イベントを届ける。`SagaLifecycle.end()` で追跡を終える。 |
| `EventScheduler.schedule` | 指定時間後に `OrderPaymentDeadlineExpired` が発行されるように予約する。 |
| `CommandGateway.send` | 次の処理へコマンドを送る。処理の結果は別途イベントで受け取る。 |

## 4. 公式コードを読む 【公式】

### ポリシーは、成立した事実を次の依頼につなぐ

[OrderFulfillmentPolicy.java の 8–17 行](src/main/java/org/example/cqrsesbooksamples/chapter08/_07/OrderFulfillmentPolicy.java#L8-L17)

全文：[OrderFulfillmentPolicy.java](完成形/事実ごとに次を決めるポリシー/OrderFulfillmentPolicy.java)

```java
public record OrderFulfillmentPolicy(CommandGateway commandGateway) {
    @EventHandler
    public void on(OrderPaidEvent event) {
        commandGateway.send(new InitiateShipmentCommand(event.orderId()));
    }

    @EventHandler
    public void on(InventoryReservedEvent event) {
        commandGateway.send(new NotifyCustomerCommand(event.orderId()));
    }
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 8–10 | Axon が `OrderPaidEvent` を受けると、外部にコマンドを送るための `CommandGateway` を持つポリシーを呼ぶ。 |
| 11–12 | 支払った注文のIDを出荷依頼に移す。出荷完了の事実は、この依頼を処理した側が別途発行する。 |
| 14–17 | 在庫を確保した事実から通知を依頼する。この二つのルールに、注文ごとの進行状態は要らない。 |

【独自例】支払いから出荷を指示する変換は [`Process.OnPaid`](go/order.go) に当たる。Go 版は次のサーガの考えに合わせ、支払待ちの時だけ指示を返す。在庫確保からの通知は公式例で扱う。

`_09` は同じ支払済みから出荷への変換に `batchId` を添える。注文IDが出荷する対象を示し、メタデータの `batchId` は一連のメッセージを関連づける。Go 版は注文IDでの照合までを扱う。 [`OrderFulfillmentPolicy.on`](src/main/java/org/example/cqrsesbooksamples/chapter08/_09/OrderFulfillmentPolicy.java#L15-L21)

### サーガは、注文ごとに決済結果と期限を突き合わせる

[OrderProcessSaga.java の 31–48 行](src/main/java/org/example/cqrsesbooksamples/chapter08/_11/OrderProcessSaga.java#L31-L48)

全文：[OrderProcessSaga.java](完成形/決済と期限を待つサーガ/OrderProcessSaga.java)

```java
@StartSaga
@SagaEventHandler(associationProperty = "orderId")
public void on(OrderCreatedEvent event) {
    this.orderId = event.orderId();
    commandGateway.send(new ProcessPaymentCommand(event.orderId(), event.amount()));
    eventScheduler.schedule(PAYMENT_TIMEOUT, new OrderPaymentDeadlineExpired(event.orderId()));
}

@SagaEventHandler(associationProperty = "orderId")
public void on(PaymentCompletedEvent event) {
    this.paymentCompleted = true;
    commandGateway.send(new ShipOrderCommand(event.orderId()));
}

@SagaEventHandler(associationProperty = "orderId")
public void on(OrderShippedEvent event) {
    SagaLifecycle.end();
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 31–34 | 注文作成で追跡を始める。Axon は後続のイベントを `orderId` の関連づけでこのサーガに届ける。 |
| 35–36 | 決済を指示し、30分後に期限イベントが届くよう予約する。 |
| 39–43 | 支払完了を記憶して出荷を指示する。同じサーガへの期限イベントが後で来ても、この記録で分岐できる。 |
| 45–48 | 出荷完了で追跡を終える。 |

[OrderProcessSaga.java の 50–64 行](src/main/java/org/example/cqrsesbooksamples/chapter08/_11/OrderProcessSaga.java#L50-L64)

全文：[OrderProcessSaga.java](完成形/決済と期限を待つサーガ/OrderProcessSaga.java)

```java
@SagaEventHandler(associationProperty = "orderId")
public void on(PaymentFailedEvent event) {
    commandGateway.send(new ReleaseInventoryCommand(event.orderId()));
    commandGateway.send(new NotifyCustomerOfFailureCommand(event.orderId()));
    SagaLifecycle.end();
}

@SagaEventHandler(associationProperty = "orderId")
public void on(OrderPaymentDeadlineExpired event) {
    if (paymentCompleted) {
        return;
    }
    commandGateway.send(new CancelOrderCommand(event.orderId()));
    SagaLifecycle.end();
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 50–55 | 決済失敗には、確保済み在庫を戻す補償と失敗通知を指示して終了する。 |
| 57–64 | 支払完了を記憶していれば継続する。支払待ちなら取消を指示して終了する。 |

【独自例】[`Start`、`Process.OnPaid`、`OnShipped`、`OnFailed`、`Tick`](go/order.go) が各入口に当たる。Go 版は時計を注入し、期限イベントの到着を `Tick` の呼び出しで表す。

### 投影は、注文の事実を照会用の列に写す

[OrderSummaryProjection.java の 14–33 行](src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryProjection.java#L14-L33)

全文：[OrderSummaryProjection.java](完成形/注文概要への投影/OrderSummaryProjection.java)

```java
@EventHandler
public void on(OrderCreatedEvent event) {
    var summary = new OrderSummary(event.orderId());
    summary.setAmount(event.amount());
    repository.save(summary);
}

@EventHandler
public void on(PaymentCompletedEvent event) {
    var summary = repository.findById(event.orderId()).orElseThrow();
    summary.setPaymentCompleted(true);
    repository.save(summary);
}

@EventHandler
public void on(OrderShippedEvent event) {
    var summary = repository.findById(event.orderId()).orElseThrow();
    summary.setStatus(OrderStatus.SHIPPED);
    repository.save(summary);
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 14–19 | 注文作成から金額つきの行を作る。 |
| 21–26 | 支払完了で同じ注文の行を更新する。先に作成イベントが反映され、対象行があることが前提。 |
| 28–33 | 出荷完了を同じ行に反映する。画面はこの行を読めば金額・支払・出荷の状態を取得できる。 |

【独自例】[`Projection.OnCreated`、`OnPaid`、`OnShipped`](go/order.go) が同じ更新を行う。サーガの `OnPaid` は次の依頼を作り、投影の `OnPaid` は照会用の状態を更新する。

## 5. 実際の値で追う

【独自例】注文 `o-1`、金額 `2400`、作成時刻 `10:00 UTC` とする。期限切れ・成功・失敗は別々の経路である。

| 時点・経路 | 値と結果 【独自例】 | 対応するメソッド 【公式】 | Go 関数 【独自例】 |
| --- | --- | --- | --- |
| `10:00` 作成 | `ProcessPayment(o-1, 2400)` を指示、期限は `10:30` | `OrderProcessSaga.on(OrderCreatedEvent)` | `Start` |
| 期限切れ | `10:29` は指示なし。`10:30` に `CancelOrder(o-1)` を一度返す | `on(OrderPaymentDeadlineExpired)` | `Process.Tick` |
| 支払成功 | `10:29` に `ShipOrder(o-1)` を返す。`10:30` は指示なし | `on(PaymentCompletedEvent)`、期限ハンドラ | `Process.OnPaid`、`Tick` |
| 決済失敗 | 在庫解放と失敗通知を指示し、追跡を終える | `on(PaymentFailedEvent)` | `Process.OnFailed` |
| 支払成功の表示 | 作成・支払・出荷を投影すると `2400 / 支払済み / 出荷済み` が読める | `OrderSummaryProjection.on` 群 | `Projection.OnCreated`、`OnPaid`、`OnShipped`、`Find` |

【公式】`_21` の結合例では、注文を進めるポリシーと照会を更新する投影を別に動かす。投影に失敗したイベントは `order-projection` のデッドレターキューに隔離できる。先のイベントが未反映の注文には、同じ順序制御単位の後続イベントを先行適用しない。Go の `ErrMissingOrder` は失敗を呼び手に返すところまでを扱う。 [`AxonConfig`](src/main/java/org/example/cqrsesbooksamples/chapter08/_21/AxonConfig.java) [結合テスト](src/test/java/org/example/cqrsesbooksamples/chapter08/_21/OrderProcessIntegrationTest.java#L80-L98)

## 6. Axon の自動処理と Go の明示処理の対応表

| Axon 【公式】 | Go 【独自例】 |
| --- | --- |
| 関連値でサーガを検索 | 呼び手が `Process` を選び、受信時に `OrderID` を照合 |
| スケジューラが期限イベントを配信 | 注入時計の値を進めて `Tick` を呼ぶ |
| ゲートウェイが指示を配送 | 型付きの指示を返し、テストが観察 |
| プロセッサが投影に事実を配送 | テストが `Projection` に事実を明示的に届ける |

## 7. Go 実装の解説 【独自例】

`Process` は後続コマンドを決める状態を持つ。`Projection` は照会に必要な値を持ち、サーガの進行とは独立して追いつく。 [サーガと投影](go/order.go)

## 8. 動かし方

リポジトリのルートで実行する。

```sh
go test ./08/...
```

## 9. 失敗例と試す問い 【独自例】

`TestDeadlineAndLatePayment` は期限処理後の支払結果から出荷が指示されないことを確かめる。`TestPaidOrderProjectsAndDoesNotTimeOut` では作成より先に支払いを投影すると `ErrMissingOrder` になる。 [テスト](go/order_test.go)

1. `Tick` で支払済みを見落とすと、出荷指示の後に何が起きるか。
2. `10:30` ちょうどに支払結果と期限処理が並んだ場合、二つの順で呼んで結果を比べる。
3. 通知に失敗したとき、在庫を二重に解放せず通知だけを再試行するには、何を保存するか。

## 10. 簡略化と限界 【独自例】

サーガと投影はメモリ上にあり、時計をポーリングして順に処理する。サーガ状態・期限・配送位置の永続化、外部決済、再試行・冪等キー、デッドレターキューは省いた。支払結果と期限が同時に届いた場合は処理順で結果が決まる。時刻で優先順位を約束する場合は、決済時刻の定義と遅配時の精算が要る。

## 11. 抜けの点検 【公式】

- 本体の `_01`、`_07`、`_09`、`_11`、`_15`、`_18`、`_21` は地図で扱った。`_07`、`_09`、`_11`、`_15` は公式コードを読む節、`_21` は値の追跡の末尾でも扱った。Go の模型は注文の進行と照会に絞り、`_01` の在庫集約の増減と `_18`・`_19` の決済APIのプロトコルは地図に示した。
- テストの `_01`、`_05`、`_07`、`_09`、`_11`、`_15`、`_18`、`_19`、`_21` は地図で扱った。`_05` と `_19` はテストだけがある。`_05` のイベントの版変換は第3章のコードを参照するため、この章での再実装は省いた。
- 章直下とリソースの `META-INF/spring` は地図の設定欄で扱った。テスト用アプリの起動クラスは対象範囲を指定する補助なので個別解説を省いた。この章に公式スニペット用ディレクトリはない。
