# 第6章の公式サンプルを Go で読む

Java の全文：[第6章の完成形](完成形/README.md)

## 1. この章の核心【公式】

- 支払いの受付、外部 API の応答、支払いの完了は別の事実として記録できる。着金待ちの銀行振込では違いが目に見える。[PaymentsController.post](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentsController.java)、[BankTransferCompleteHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferCompleteHandler.java)。
- 外部 API の業務上の拒否と呼び出しの失敗を分けると、前者を利用者へ返し、後者を再試行や運用に渡せる。[CreditService.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditService.java)、[再試行付きの CreditService.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_09/CreditService.java)、[CreditRetrySchedulingHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetrySchedulingHandler.java)。
- 集約が判断のために覚える状態と、利用者が照会する結果は別々に作れる。集約に拒否遷移がなくても、投影は拒否イベントを受けて `FAILED` を返せる。[PaymentProcess](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcess.java)、[PaymentStatusProjection.on / handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentStatusProjection.java)。
- 同じ HTTP 応答で最終結果を返す入口も、内部では非同期の完了を待つ。ポーリングは照会を繰り返し、購読クエリは先に購読してから更新を待つ。[PaymentPollingController.requestPaymentSyncPolling](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentPollingController.java)、[PaymentController.requestPaymentSync](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentController.java)。

ここで扱う範囲はリポジトリの公式サンプルである。書籍本文の記述は未確認。

## 2. 公式サンプルの地図【公式】

`BankTransferService` など、ソースに「削除済み」と注記がある例も、このリポジトリに残っている実装として読める。

| パッケージ | `src/main` の入口と論点 | `src/test` の入口 |
|---|---|---|
| 直下 | [PooledProcessorDefaultConfig](src/main/java/org/example/cqrsesbooksamples/chapter06/PooledProcessorDefaultConfig.java) がイベント処理方式を設定 | [PollingPaymentIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter06/PollingPaymentIntegrationTest.java)、[SyncPaymentIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter06/SyncPaymentIntegrationTest.java) が待機から最終応答までを検査 |
| `_01` 受付と集約 | [PaymentsController.post](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentsController.java) が口座を照会し受付 ID を返す。[PaymentProcess.create / complete / applyEvent](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcess.java) と [PaymentProcessAggregateAdapter.handle / on](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessAggregateAdapter.java) が状態遷移を扱う | [PaymentFlowIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentFlowIntegrationTest.java) |
| `_01` 外部連携 | [PaymentProcessCreditPaymentHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCreditPaymentHandler.java) と [PaymentProcessStartBankTransferHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessStartBankTransferHandler.java) が決済手段を振り分ける。[CreditService.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditService.java) と [BankTransferService.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferService.java) が API 結果を事実に変える | [PaymentProcessCreditPaymentHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCreditPaymentHandlerTest.java)、[PaymentProcessStartBankTransferHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessStartBankTransferHandlerTest.java)、[CreditServiceTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_01/CreditServiceTest.java)、[BankTransferServiceTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferServiceTest.java) |
| `_01` 完了と通知 | [PaymentProcessCompleteHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCompleteHandler.java) と [BankTransferCompleteHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferCompleteHandler.java) が完了を依頼し、[PaymentProcessNotificationHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessNotificationHandler.java) → [NotificationService](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/NotificationService.java) が完了通知を扱う | [NotificationServiceIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_01/NotificationServiceIntegrationTest.java) |
| `_02` | [PaymentCommandHandler.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_02/PaymentCommandHandler.java) が口座照会と支払い開始の組み立てを担う | [PaymentCommandHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_02/PaymentCommandHandlerTest.java) |
| `_09` | [CreditService.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_09/CreditService.java) が最大3回まで呼び出し、再試行を使い切った通信例外・非200応答を失敗イベントにする | [RetryingCreditServiceTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_09/RetryingCreditServiceTest.java) |
| `_10` | [CreditRetrySchedulingHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetrySchedulingHandler.java) が失敗から次の試行を時刻指定で予約し、[CreditRetryExecutionHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetryExecutionHandler.java) が予約済みイベントからコマンドを送る | [CreditRetrySchedulingHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetrySchedulingHandlerTest.java)、[CreditRetryExecutionHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetryExecutionHandlerTest.java) |
| `_24` | [PaymentPollingController.requestPaymentSyncPolling](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentPollingController.java) がポーリング、[PaymentController.requestPaymentSync](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentController.java) が購読クエリ、[PaymentStatusProjection.on / handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentStatusProjection.java) が照会値と更新通知を担う | 直下の [PollingPaymentIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter06/PollingPaymentIntegrationTest.java) と [SyncPaymentIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter06/SyncPaymentIntegrationTest.java) |
| `_26` | [TodoListAggregate.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_26/TodoListAggregate.java) が項目の関連付けと作成依頼を別の事実に分け、[TodoItemCreationHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_26/TodoItemCreationHandler.java) が別集約に作成を依頼する | [TodoListAggregateTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_26/TodoListAggregateTest.java)、[TodoItemCreationHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_26/TodoItemCreationHandlerTest.java)、[TodoItemAggregateTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_26/TodoItemAggregateTest.java) |
| `_30` | [TodoListAggregate.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListAggregate.java) が項目追加の事実を起こし、[TodoItemMaterializationHandler.on](src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemMaterializationHandler.java) がその事実から項目の作成を依頼する | [TodoListAggregateTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListAggregateTest.java)、[TodoItemMaterializationHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemMaterializationHandlerTest.java)、[TodoItemAggregateTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemAggregateTest.java) |
| `_34` | [TodoListAggregate の登録コンストラクタ](src/main/java/org/example/cqrsesbooksamples/chapter06/_34/TodoListAggregate.java) がリストと初期項目の事実を記録し、同じ入口で項目集約も作成する | [TodoListAggregateTest](src/test/java/org/example/cqrsesbooksamples/chapter06/_34/TodoListAggregateTest.java) |

## 3. Java を読むための最小限【公式】

[ルートの Gradle 設定](../build.gradle.kts)で Axon `4.13.1` を指定している。

| 注釈・API | 読むときに見ること |
|---|---|
| `@CommandHandler`、`CommandGateway.send / sendAndWait` | Axon が対応するハンドラにコマンドを送る。`sendAndWait` が待つのは送ったコマンドの結果で、後続の決済・通知とは別。 |
| `AggregateLifecycle.apply`、`@EventSourcingHandler` | 受付や完了を集約のイベントとし、その場と復元の両方で状態に反映する。 |
| `EventGateway.publish`、`@EventHandler` | サービスが決済結果をイベントとして公開し、Axon が後続ハンドラへ届ける。`CreditAcceptedEvent` を受けて完了コマンドを送る判断はハンドラが持つ。 |
| `@DisallowReplay` | リプレイ中に該当ハンドラを呼ばない指定。再生で通知や外部呼び出しを再実行する経路を閉じる。 |
| `@QueryHandler`、`subscriptionQuery`、`QueryUpdateEmitter.emit` | Axon が照会を配送し、投影が通知した後続の更新を該当の購読に渡す。ポーリングでは普通の `query` を繰り返す。 |
| `EventScheduler.schedule` | 遅延イベントを予約する。再試行回数の判定と、どのコマンドを再送するかはコードが決める。 |

## 4. 公式コードを読む

### 完了を判断する処理と、完了を反映する処理を分ける【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessAggregateAdapter.java#L50-L67)

全文：[PaymentProcessAggregateAdapter.java](完成形/支払いの受付と結果照会/PaymentProcessAggregateAdapter.java)

```java
    @CommandHandler
    public void handle(CompletePaymentProcessCommand command) {
        var event = paymentProcess.complete();
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(PaymentProcessEvent event) {
        if (paymentProcess != null) {
            paymentProcess = paymentProcess.applyEvent(event);
        } else {
            if (event instanceof PaymentProcessAcceptedEvent started) {
                paymentProcess = PaymentProcess.applyEvent(started);
            } else {
                throw new IllegalStateException("Expected PaymentProcessAcceptedEvent");
            }
        }
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 50–54 | Axon が完了コマンドを対象の集約へ届ける。`PaymentProcess.complete` が `STARTED` かを判断して完了イベントを返し、アダプターが `apply` に渡す。 |
| 56–66 | 保存された先頭の受付で状態を作り、以降の事実も順に反映する。復元で `complete` は呼ばれない。 |

【公式】受付イベントには金額と手段があり、外部決済の依頼に使える。集約の状態は支払い ID、口座 ID、進行状態で、完了の判断に金額や手段を使わない。[`PaymentProcess.create / complete / applyEvent`](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcess.java#L5-L38)。

【独自例】[Go の `Workflow.Start` / `Advance` / `process.apply` / `process.complete`](go/payment.go)。完了側の状態には支払い ID と完了済みかだけを置く。完了の事実に口座 ID を含める公式と、完了の事実が支払い ID だけを持つ Go 版では、反映で保持する値が異なる。

### API の応答を、その後の判断に使える事実へ変える【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter06/_09/CreditService.java#L43-L68)

全文：[CreditService.java](完成形/呼び出し中のカード決済再試行/CreditService.java)

```java
    @CommandHandler
    public void handle(ExecuteCreditPaymentCommand command) {
        var result = Try.of(() -> Retry.decorateSupplier(retry,
            () -> creditApi.makePayment(new CreditMakePaymentRequest(
                command.paymentProcessId(), command.accountId(), command.amount()))
        ).get());

        if (result.isFailure()) {
            // 接続エラー等で再試行を使い切った場合も失敗イベントを発行する
            eventGateway.publish(new CreditMakePaymentFailedEvent(command, result.getCause().getMessage()));
            return;
        }

        var response = result.get();
        if (response.statusCode() != 200) {
            // 再試行を使い切ってもHTTPが失敗のままなら、基本パターンと同じ扱いで失敗イベントを発行する
            eventGateway.publish(new CreditMakePaymentFailedEvent(command, "HTTP " + response.statusCode()));
            return;
        }

        if (response.accepted()) {
            eventGateway.publish(new CreditAcceptedEvent(command.paymentProcessId()));
        } else {
            eventGateway.publish(new CreditRejectedEvent(command.paymentProcessId()));
        }
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 43–48 | サービス宛てのコマンドで API を呼ぶ。同じ支払い ID をリクエストに渡し、呼び出しの再試行はこの実行の中で待つ。 |
| 50–61 | 例外または非200のままなら、呼び出しの失敗を公開する。イベントには依頼コマンドと理由が残る。 |
| 63–67 | 正常に応答を得てから、業務上の承認か拒否かを判別する。正常応答の拒否は決済結果であり、通信失敗に対する再試行の対象外である。 |

【公式】[`_01/CreditService.handle`](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditService.java#L12-L25) は1回の応答を分岐し、API 例外を捕捉する処理はここにない。[`_09/CreditService` の設定](src/main/java/org/example/cqrsesbooksamples/chapter06/_09/CreditService.java#L31-L40) は非200を含めて最大3回、試行間隔5秒とする。承認の後は [`PaymentProcessCompleteHandler.on`](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCompleteHandler.java) が完了を依頼する。

【公式】銀行振込の [`BankTransferService.handle`](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferService.java#L13-L32) は依頼の受付番号か呼び出し失敗を公開する。着金という別の事実を受ける [`BankTransferCompleteHandler.on`](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferCompleteHandler.java#L10-L17) が完了を依頼する。

【独自例】[Go の `Workflow.execute` / `DetectTransfer`](go/payment.go) と [`CreditAPI`](go/credit_api.go)・[`BankAPI`](go/bank_api.go)。Go の振込では検知を入力する際に受付番号が一致するかまで確かめる。

### 失敗の事実から、次回の再試行を予約する【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetrySchedulingHandler.java#L27-L44)

全文：[CreditRetrySchedulingHandler.java](完成形/失敗イベントからの再試行予約/CreditRetrySchedulingHandler.java)

```java
    @DisallowReplay
    @EventHandler
    public void on(CreditMakePaymentFailedEvent event) {
        var count = event.command().count();
        if (count >= MAX_RETRY) {
            // 上限に達したら再試行を打ち切り、運用フローへ引き渡す
            eventGateway.publish(new CreditMakePaymentCriticalErrorOccurredEvent());
            return;
        }

        // 指数バックオフ（5秒, 10秒, 20秒…上限60秒）で次の試行を予約する
        var delay = Math.min(5L << count, 60L);
        var command = event.command().countUp();
        eventScheduler.schedule(
            Duration.ofSeconds(delay),
            new ExternalRetryRequestedEvent(command)
        );
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 27–35 | 通信などの失敗を受けて次の手を決めるポリシー。試行コマンドの `count` が上限の `5` に達したら、再試行の予約に代えて運用向けのイベントを出す。 |
| 37–43 | `count=0` の失敗なら5秒後、`count=1` の失敗なら10秒後を予約する。次の依頼は `countUp` で回数を進める。過去の失敗をリプレイして再予約しないよう、入口に `@DisallowReplay` を付ける。 |

【公式】[`CreditRetryExecutionHandler.on`](src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetryExecutionHandler.java#L11-L15) が予約から届いたイベントを受けてコマンドを再送する。両コードは失敗を受けた時点と、次の依頼を出す時点を分ける。対応するコードはあるが、サンプルで使用するスケジューラの永続化保証は未確認。

【独自例】[Go の `Workflow.Advance`](go/payment.go) は事実から次の操作を選ぶ部分に対応する。Go では通信失敗を `Uncertain` と照会でき、この状態から `Advance` すると `ErrInvalidStep` を返す。支払い結果の照合が必要なケースとして教材では再送を省いた。

### クライアントが見る確定結果を、照会側で待つ【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentPollingController.java#L35-L52)

全文：[PaymentPollingController.java](完成形/支払いの受付と結果照会/PaymentPollingController.java)

```java
    public Mono<PaymentResult> requestPaymentSyncPolling(@RequestBody PaymentRequest request) {
        var processId = UUID.randomUUID();
        logger.info("Payment Process ID (polling): {}", processId);

        return Mono.fromFuture(() -> commandGateway.send(new StartPaymentCommand(
                processId, request.accountId(), request.amount(), request.method())))
            .then(Mono.fromFuture(() -> queryGateway.query(
                    new PaymentStatusQuery(processId),
                    ResponseTypes.instanceOf(PaymentStatus.class)))
                .map(status -> {
                    if (status.isCompleted() || status.isFailed()) {
                        return new PaymentResult(processId, status);
                    }
                    throw new IllegalStateException("not yet");
                })
                .retryWhen(Retry.fixedDelay(60, Duration.ofMillis(500)))
                .timeout(Duration.ofSeconds(30)));
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 35–43 | 支払い ID を採番して開始コマンドを一回送り、その後に同じ ID の照会を始める。 |
| 44–49 | 照会側が完了または失敗と答えた時点で最終結果を返す。途中なら再照会につながるエラーにする。 |
| 50–52 | 500ms 間隔で照会側の処理を再試行し、30秒で待機を打ち切る。照会の再試行で開始コマンドは再送しない。 |

【公式】[`PaymentStatusProjection`](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentStatusProjection.java#L27-L52) は受付・完了・拒否をそれぞれ `PENDING`・`COMPLETED`・`FAILED` に変え、未投影の ID にも `PENDING` を返す。[`PaymentController.requestPaymentSync`](src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentController.java#L34-L61) は開始を送る前に購読を準備し、同じ投影から終端状態の通知を受けて閉じる。繰り返し照会なしで更新を受けるには、結果を流す前に購読を用意して取りこぼす窓を閉じる必要がある。

【独自例】[Go の `StatusProjection.CatchUp` / `Poll`](go/status.go)。テストが投影を進める前後に同じ ID を照会する。タイマーによる繰り返しと購読通知は、上の公式コードで読む。

## 5. 実際の値で追う

### `pay-1` を `1,200` 円で受け付ける【独自例】

| 手順 | 【公式】対応する入口 | 【独自例】呼び出しと観測 |
|---|---|---|
| 受付 | `PaymentsController.post` → `PaymentProcess.create` | `Start(pay-1, a-1, 1200, Credit)` で `PaymentAccepted`。決済 API の呼び出しは `0` 回。最初の `CatchUp` 後に `Poll` が `Pending` を返す |
| 決済依頼 | `PaymentProcessCreditPaymentHandler.on` → `CreditService.handle` | `Advance` が `CreditAPI.Charge` を呼び、`Approved` を `CreditAccepted` として保存 |
| 完了 | `PaymentProcessCompleteHandler.on` → `PaymentProcess.complete` | 次の `Advance` が `PaymentCompleted` を保存。`CatchUp` 後の `Poll` が `Completed` を返す |
| 通知 | `PaymentProcessNotificationHandler.on` → `NotificationService` | 次の `Advance` が通知関数を呼び、`CompletionNotified` を保存 |

`Start(...)` は表中の略記。実際は `Request` を一つ渡す。

| 外部で起きたこと | 【公式】該当する事実 | 【独自例】Go の記録と照会 |
|---|---|---|
| クレジットの業務上の拒否 | `CreditRejectedEvent` | `CreditRejected` → `Rejected`。完了通知は `0` 回 |
| クレジットの応答がタイムアウト | `_09/CreditService.handle` の再試行後の `CreditMakePaymentFailedEvent` | `CreditCallFailed` → `Uncertain`。決済の成否は外部との照合が必要 |
| 振込依頼で例外 | `BankTransferRequestFailedEvent` | `BankTransferFailed` → `Uncertain` |
| 振込依頼が `bank-7` で受理される | `BankTransferRequestedEvent` | `BankTransferAsked` → `AwaitingBank`。`DetectTransfer(pay-2, bank-7)` の後に `Advance` で完了。投影までは照会値が `AwaitingBank` |

【公式】`_24/PaymentStatusProjection` が `FAILED` にするのは `CreditRejectedEvent` である。通信失敗の照会値 `Uncertain` や入金待ちの照会値 `AwaitingBank` は独自例の設計。公式のポーリングは `500ms` 間隔の再試行と `30` 秒のタイムアウトを指定している。

【公式】通知サービスの HTTP 呼び出しはコメントで示されている。コードは支払い集約を取得して、`PaymentCompletionNotifiedEvent` を公開する。[NotificationService.handle](src/main/java/org/example/cqrsesbooksamples/chapter06/_01/NotificationService.java)。

## 6. Axon の自動処理と Go の明示処理の対応表

| 【公式】Axon が担当 | 【独自例】Go で見える箇所 |
|---|---|
| コマンドを集約またはサービスに配送 | `Start` で受け付け、`Advance` が最後の事実から次の一手を選ぶ |
| 受付・完了のイベントを集約に反映 | `process.apply` が ID と完了済みかを復元。`process.complete` が新しい完了を判断して反映 |
| 外部結果イベントを後続ハンドラに配送 | `execute` が API 応答を記録用の事実に変換。次の `Advance` がその事実を読む |
| 投影や照会に配送し、購読なら更新を流す | `CatchUp` と `Poll` を明示的に呼ぶ。テストが呼ぶ順序を進める |
| リプレイ中は抑止指定のハンドラを呼ばない | `CatchUp` が読み取り状態だけを更新し、`Advance` を呼ばない |

## 7. Go 実装の解説【独自例】

[支払い処理](go/payment.go)は、外部の結果が届くまで `Advance` の次の呼び出しを待つ。API の呼び出しは [CreditAPI](go/credit_api.go) と [BankAPI](go/bank_api.go) の先に置いた。`process.apply` は集約が次の完了を判断するために必要な値だけを保持する。

[照会モデル](go/status.go)は別のカーソルで事実を読み、`Poll` で照会時点の値を返す。受付前と、受付済みだがまだ投影されていない場合は、どちらも `ok=false` である。

【公式】ToDo の例でも、どの事実から別集約を動かすかが変わる。[`_26/TodoListAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter06/_26/TodoListAggregate.java) は関連付けと作成依頼を別々に記録する。[`_30/TodoListAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListAggregate.java) は項目追加という一つの事実を元に、別ハンドラが項目の作成を依頼する。[`_34/TodoListAggregate`](src/main/java/org/example/cqrsesbooksamples/chapter06/_34/TodoListAggregate.java) は登録コマンドを処理する中で別集約も作り、後続の作成依頼を待つ経路を省く。

【独自例】[テスト](go/payment_test.go)は応答を固定した外部 API、決め打ちの ID、通知を記録する関数を使う。待ち時間を入れずに、コマンド受付と外部処理、投影、通知を別々に進められる。

## 8. 動かし方【独自例】

リポジトリのルートで実行する。

```bash
go test ./06/... -v
go vet ./06/...
```

## 9. 失敗例と試す問い【独自例】

`TestCreditOutcome` はタイムアウトと業務上の拒否が別の事実・照会値になることを検査する。成功例では通知前に新しい投影を作り、決済の依頼回数が `1`、通知が `0` のまま `Completed` を再現できることも確かめる。`TestBankTransfer` は振込依頼の受付だけでは完了できず、異なる受付番号でも入金確認できないことを検査する。

1. 通信失敗を `CreditRejected` に変えると、テストのどの事実と照会値が崩れるか。外部では引き落とし済みだった場合、利用者は表示から何を誤解するか。
2. `TestBankTransfer` の完了後の `CatchUp` を外すと、次の照会までどの値が見えるか。
3. `CatchUp` から `Advance` を呼ぶ変更を考える。古いイベントの再生で決済や通知が動くと、誰の操作が再実行されるか。

## 10. 簡略化と限界【独自例】

一人のワーカーがインメモリのログを順番に進める。口座照会、HTTP、タイマー、購読クエリ、再試行のスケジュールは公式コードで読む。ToDo の例はイベントを受けて別集約を作る設計を比較する補助資料である。

外部 API が処理した後に応答が消えると、ローカルの失敗イベントだけでは決済されていないことを証明できない。本番の自動再試行には、支払い ID などで外部側にも重複排除できる契約と、結果照合が要る。通知も送信から事実の保存までに停止すれば重複しうる。永続ログ、カーソル、配信、リプレイ時の副作用抑止を設計する。

## 11. 抜けの点検【公式】

| 範囲 | 確認したディレクトリと扱い |
|---|---|
| `src/main/java` の章パッケージ | 直下、`_01`、`_02`、`_09`、`_10`、`_24`、`_26`、`_30`、`_34` を第2節で扱った。`_01`、`_09`、`_10`、`_24` は第4節、ToDo の `_26`、`_30`、`_34` の作成方式は第7節で比較した。`_02` は支払いの受け付けを移す入口の例として第2節に置いた。ToDo は外部決済結果と状態照会を扱う Go の模型には含めない。 |
| `src/test/java` の章パッケージ | 直下、`_01`、`_02`、`_09`、`_10`、`_26`、`_30`、`_34` を第2節で扱った。 |
| `src/main/resources`、`META-INF`、`META-INF/spring` | 起動時のプロセッサなどの設定。支払いの状態遷移と照会の説明では個別設定の解説を省いた。 |
