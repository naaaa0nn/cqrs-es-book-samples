# 第4章の公式サンプルを Go で読む

Java の全文：[第4章の完成形](完成形/README.md)

## 1. この章の核心【公式】

- 同じ文書の評価でも、判断に必要なのは「その利用者が評価済みか」である。文書と `(documentId, userId)` ごとの評価を分け、件数は投影で集計する。[Helpful](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/Helpful.java)、[DocumentViewProjection](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentViewProjection.java)。
- 在庫残数の判定は商品の在庫集約で行い、請求書の明細と合計は同じ請求書集約で更新する。一度の判断で守る条件が、集約の境界を決める。[Inventory.reserve](src/main/java/org/example/cqrsesbooksamples/chapter04/_20/Inventory.java)、[Invoice.addInvoiceLine](src/main/java/org/example/cqrsesbooksamples/chapter04/_40/Invoice.java)。
- 複数集約にまたがる送金は、二口座を同じトランザクションで更新する例と、事実を受け取るたびに次の操作を指示するサーガの例がある。サーガで入金が失敗した場合は、引き落としを帳消しにする返金を別の操作として行う。[MoneyTransferApplicationService.transfer](src/main/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferApplicationService.java)、[TransferProcessingSaga.on](src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSaga.java)。
- 拒否の表し方は、呼び手がどう扱うかで変わる。二重解除は例外や結果型で表せる。引き落としの拒否は、サーガが続きを判断できるようイベントで表す。[Helpful.unmark（例外）](src/main/java/org/example/cqrsesbooksamples/chapter04/_09/Helpful.java)、[Helpful.unmark（Either）](src/main/java/org/example/cqrsesbooksamples/chapter04/_11/Helpful.java)、[Account.debit](src/main/java/org/example/cqrsesbooksamples/chapter04/_39/Account.java)。

ここで扱う範囲はリポジトリの公式サンプルである。書籍本文の記述は未確認。

## 2. 公式サンプルの地図【公式】

「直下」は章の Java パッケージ直下を指す。テスト欄はコードの意図を確かめるための入口である。`_09` や `_36` など、ソースに「削除済み」と注記がある例も、このリポジトリに残っている実装として読める。

| パッケージ | `src/main` の入口と論点 | `src/test` の入口 |
|---|---|---|
| 直下 | [PooledProcessorDefaultConfig](src/main/java/org/example/cqrsesbooksamples/chapter04/PooledProcessorDefaultConfig.java) がイベント処理方式を設定 | [OrderSagaEndToEndTest](src/test/java/org/example/cqrsesbooksamples/chapter04/OrderSagaEndToEndTest.java) が注文から在庫確保・完了までを接続 |
| `_01` | [DocumentAggregateAdapter](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentAggregateAdapter.java) と [HelpfulAggregateAdapter.handle / on](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulAggregateAdapter.java) が別集約。[DocumentViewProjection.on](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentViewProjection.java) が件数を更新し、[DocumentQueryHandler.handle](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentQueryHandler.java) が照会。[AxonExceptionAdvice.handle](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/AxonExceptionAdvice.java) が集約未発見を HTTP 404 に変換 | [DocumentHelpfulIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentHelpfulIntegrationTest.java)、[DocumentViewConcurrencyTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentViewConcurrencyTest.java)、[AxonExceptionAdviceTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_01/AxonExceptionAdviceTest.java) |
| `_09` | [Helpful.unmark](src/main/java/org/example/cqrsesbooksamples/chapter04/_09/Helpful.java) が二重解除をドメイン例外で拒否 | [HelpfulDomainExceptionTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_09/HelpfulDomainExceptionTest.java) |
| `_11` | [Helpful.unmark](src/main/java/org/example/cqrsesbooksamples/chapter04/_11/Helpful.java) が拒否またはイベントを `Either` で返す | [HelpfulEitherTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_11/HelpfulEitherTest.java) |
| `_15` | [テーブル定義](snippets/traditional-tables.sql)は評価を文書・利用者の複合キーで保持。[照会 SQL](snippets/join-aggregation-query.sql) は結合・集計と集計済みの行の取得を比較 | [TraditionalTablesQueryTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_15/TraditionalTablesQueryTest.java) |
| `_20` | [Inventory.reserve / release](src/main/java/org/example/cqrsesbooksamples/chapter04/_20/Inventory.java) が注文ごとの確保を判断。[InventoryAggregateAdapter](src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryAggregateAdapter.java) がイベントを適用し、[ProductInventoryProjection](src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductInventoryProjection.java) が商品と在庫を照会用に組み立てる | [InventoryAggregateAdapterTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryAggregateAdapterTest.java)、[WarehouseIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_20/WarehouseIntegrationTest.java) |
| `_22` | [Inventory.add / applyEvent](src/main/java/org/example/cqrsesbooksamples/chapter04/_22/Inventory.java) が追加量の判断と数量への反映を分ける | [InventoryTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_22/InventoryTest.java) |
| `_27` | [OrderController.createOrder](src/main/java/org/example/cqrsesbooksamples/chapter04/_27/OrderController.java) が在庫照会を含む注文の入口を持つ | [OrderControllerTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_27/OrderControllerTest.java) |
| `_28` | [OrderController.createOrder](src/main/java/org/example/cqrsesbooksamples/chapter04/_28/OrderController.java) が依頼を送り、[OrderCommandHandler.handle](src/main/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandHandler.java) が在庫照会と注文コマンドを組み立てる | [OrderCommandHandlerTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandHandlerTest.java)、[OrderCommandGatewayTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandGatewayTest.java) |
| `_29` | [Order.create / complete / cancel](src/main/java/org/example/cqrsesbooksamples/chapter04/_29/Order.java) と [OrderAggregateAdapter](src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderAggregateAdapter.java) が注文の状態遷移を扱う | 直下の [OrderSagaEndToEndTest](src/test/java/org/example/cqrsesbooksamples/chapter04/OrderSagaEndToEndTest.java) |
| `_32` | [OrderProcessingSaga.on](src/main/java/org/example/cqrsesbooksamples/chapter04/_32/OrderProcessingSaga.java) が明細の在庫を順次確保し、失敗時に確保済み分を解放 | [OrderProcessingSagaTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_32/OrderProcessingSagaTest.java) |
| `_33` | [OrderProcessingSaga.on](src/main/java/org/example/cqrsesbooksamples/chapter04/_33/OrderProcessingSaga.java) が複数明細に確保要求を出し、応答を集める | [ParallelOrderProcessingSagaTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_33/ParallelOrderProcessingSagaTest.java) |
| `_34` | [MoneyTransferApplicationService.transfer](src/main/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferApplicationService.java) が二口座を同一トランザクション内で保存 | [MoneyTransferServiceTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferServiceTest.java)、[MoneyTransferTransactionIntegrationTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferTransactionIntegrationTest.java) |
| `_36` | [TransferApplicationService.transfer](src/main/java/org/example/cqrsesbooksamples/chapter04/_36/TransferApplicationService.java) が取得・保存、[MoneyTransferService.transfer](src/main/java/org/example/cqrsesbooksamples/chapter04/_36/MoneyTransferService.java) が残高操作を担当 | [TransferApplicationServiceTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_36/TransferApplicationServiceTest.java) |
| `_37` | [Transfer](src/main/java/org/example/cqrsesbooksamples/chapter04/_37/Transfer.java) が送金の状態遷移、[TransferProcessingSaga.on](src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSaga.java) が次のコマンドと補償を担当 | [TransferTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_37/TransferTest.java)、[TransferProcessingSagaTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSagaTest.java) |
| `_39` | [Account.debit / credit / refund / applyEvent](src/main/java/org/example/cqrsesbooksamples/chapter04/_39/Account.java) が口座の判断と残高への反映を分ける | [EventSourcedAccountTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_39/EventSourcedAccountTest.java) |
| `_40` | [Invoice.addInvoiceLine / applyEvent](src/main/java/org/example/cqrsesbooksamples/chapter04/_40/Invoice.java) が明細追加と合計の更新を同じ集約で扱う | [InvoiceTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_40/InvoiceTest.java) |

## 3. Java を読むための最小限【公式】

サンプルの Axon は [ルートの Gradle 設定](../build.gradle.kts)で `4.13.1` を指定している。

| 注釈・API | 読むときに見ること |
|---|---|
| `@Aggregate`、`@AggregateIdentifier`、`@TargetAggregateIdentifier` | Axon が集約を登録し、コマンド側の宛先 ID で対象を解決する。`HelpfulId` は文書と利用者の組。 |
| `@CommandHandler`、`@CreationPolicy(CREATE_IF_MISSING)` | Axon がコマンドの型に対応するハンドラを呼ぶ。`MarkAsHelpfulCommand` の入口は、対象が未作成なら作成できる。 |
| `AggregateLifecycle.apply`、`@EventSourcingHandler` | 新しいイベントを集約状態に反映し、成功したコマンドの処理でイベントを保存する。復元でも保存済みイベントを同じ反映処理に渡す。 |
| `@EventHandler`、`@QueryHandler` | Axon がイベントを投影に配り、照会は別のハンドラに届ける。 |
| `@StartSaga`、`@SagaEventHandler`、`SagaLifecycle.end()` | Axon がサーガの開始、関連する ID での配送、終了を扱う。引き落としや返金の次に何を依頼するかはサーガが決める。 |
| `@Transactional`、`@ExceptionHandler` | どちらも Spring。前者は保存の境界、後者は該当例外から HTTP 応答への変換を担う。 |

## 4. 公式コードを読む

### 一人分の評価を判断し、同じ反映処理で復元する【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulAggregateAdapter.java#L25-L54)

全文：[HelpfulAggregateAdapter.java](完成形/評価の記録と件数の照会/HelpfulAggregateAdapter.java)

```java
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(MarkAsHelpfulCommand command) {
        var helpfulId = new HelpfulId(command.documentId(), command.userId());
        var event = helpful == null
            ? Helpful.create(helpfulId)
            : helpful.toggleHelpful(helpfulId);
        AggregateLifecycle.apply(event);
    }


    @CommandHandler
    public void handle(UnmarkAsHelpfulCommand command) {
        var event = helpful.unmark();
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(HelpfulEvent event) {
        if (helpful != null) {
            helpful = helpful.applyEvent(event);
        } else {
            if (event instanceof HelpfulMarkedEvent marked) {
                helpful = Helpful.applyEvent(
                    new HelpfulId(marked.documentId(), marked.userId()), marked);
            } else {
                throw new IllegalStateException("Expected HelpfulMarkedEvent");
            }
        }
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 25–33 | コマンドの文書 ID と利用者 ID の組で一人分を扱う。未作成なら最初の評価を、作成済みなら現在の `marked` に応じた事実を `Helpful` が返す。 |
| 36–40 | 解除の可否は `Helpful.unmark` が判断する。解除済みならここで例外が発生し、Axon の `apply` に渡す新しい事実は発生しない。 |
| 42–54 | Axon は新規発行時と復元時にこの反映口へ事実を渡す。最初の評価イベントから集約を組み立て、以後は保存された評価・解除を反映する。 |

【独自例】[Go の `Helpful.Toggle` / `Unmark` / `raise` / `apply` / `HelpfulStore.LoadHelpful`](go/helpful.go)。Go は判断と反映を同じ集約に閉じ、呼び出し側は読み込み・判断・保存を順に行う。復元では `apply` だけを使うので、過去の解除を現在の規則で判定し直さない。

【公式】[`_09/Helpful.unmark`](src/main/java/org/example/cqrsesbooksamples/chapter04/_09/Helpful.java#L7-L14) は二重解除で専用例外を送出し、[`_11/Helpful.unmark`](src/main/java/org/example/cqrsesbooksamples/chapter04/_11/Helpful.java#L10-L17) は通常の戻り値の失敗側に拒否を載せる。どちらも成立時に限って解除イベントを返す。Go の `ErrAlreadyUnmarked` も呼び出し側で判定できる拒否である。[`AxonExceptionAdvice.handle`](src/main/java/org/example/cqrsesbooksamples/chapter04/_01/AxonExceptionAdvice.java#L14-L24) が HTTP 404 にするのは宛先の集約が存在しない例外であり、二重解除に対する HTTP の扱いはこのコードからは分からない。

全文：[例外版の Helpful.java](完成形/評価の解除を拒否する二つの表し方/Helpful.java)・[結果型版の Helpful（結果型）.java](完成形/評価の解除を拒否する二つの表し方/Helpful（結果型）.java)

### 在庫を照会した後にも、在庫集約で確保の可否を判断する【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter04/_20/Inventory.java#L29-L47)

全文：[Inventory.java](完成形/注文の在庫確保と解放/Inventory.java)

```java
    public int reservedQuantity() {
        return reservations.values().stream().mapToInt(Integer::intValue).sum();
    }

    public InventoryEvent reserve(int quantity, String orderId) {
        if (totalQuantity - reservedQuantity() < quantity) {
            return new InventoryReservationFailedEvent(productId, orderId);
        }
        return new InventoryReservedEvent(productId, quantity, orderId);
    }

    public Optional<InventoryReleasedEvent> release(String orderId) {
        var reserved = reservations.get(orderId);
        if (reserved == null) {
            // 予約の記録がない注文（解放済みを含む）は何も起こさない
            return Optional.empty();
        }
        return Optional.of(new InventoryReleasedEvent(productId, reserved, orderId));
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 29–38 | 商品ごとの総数から確保済み数量を引く。残りが `2` 個で `3` 個の依頼なら、`orderId` を持つ失敗イベントを返す。注文側はこの事実で補償を判断できる。 |
| 40–47 | 同じ注文の確保が残っている場合に解放イベントを返す。解放済みなら事実を追加しない。 |

【独自例】[Go の `TransferBook.Step`](go/transfer.go) の `registered` 分岐が、対象集約の現在値で可否を決め、拒否も記録する点に対応する。Go では口座残高を扱う。

【公式】[`OrderController.createOrder`](src/main/java/org/example/cqrsesbooksamples/chapter04/_27/OrderController.java) と [`OrderCommandHandler.handle`](src/main/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandHandler.java#L26-L49) は、注文を作る前の照会を HTTP の入口で行うか、依頼コマンドのハンドラに持たせるかが違う。いずれも照会で残数 `3` を見た直後に別の注文が `1` 個取れる。確保時点で残数を見て判断するのは `Inventory.reserve` である。

【公式】請求書では、明細と合計の一致を同じ操作で守る。既存の合計が `300`、新しい明細が単価 `200` × `2` なら、`addInvoiceLine` は新しい合計 `700` をイベントに含め、`applyEvent` が明細と合計を一緒に反映する。[`Invoice.addInvoiceLine / applyEvent`](src/main/java/org/example/cqrsesbooksamples/chapter04/_40/Invoice.java#L21-L35)。

### 二口座の更新を同じトランザクションに収める【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferApplicationService.java#L17-L28)

全文：[MoneyTransferApplicationService.java](完成形/二口座を一括更新する送金/MoneyTransferApplicationService.java)

```java
    @Transactional
    public void transfer(AccountId from, AccountId to, Money amount) {
        Account source = accountRepository.findById(from)
            .orElseThrow(() -> new AccountNotFoundException(from));
        Account target = accountRepository.findById(to)
            .orElseThrow(() -> new AccountNotFoundException(to));

        transferService.transfer(source, target, amount);

        accountRepository.save(source);
        accountRepository.save(target);
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 17–22 | Spring のトランザクション内で送金元と送金先を取得する。口座は別々の集約である。 |
| 24–28 | 送金の判断は `MoneyTransferService` に任せ、両方の現在状態を同じトランザクションで保存する。公式の結合テストは二件目の保存を失敗させ、両口座の残高が元の値に戻ることを期待する。[トランザクションのテスト](src/test/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferTransactionIntegrationTest.java) |

【独自例】[Go の `TransferBook.Step`](go/transfer.go) は、一口座ずつ更新する場合の比較対象である。二口座を同時にコミットできるなら途中の残高を外から読めない。別々にコミットする Go 例では、入金または返金まで送金元だけが減った時点が見える。

### 入金失敗の後、返金という事実を待つ【公式】

[抜粋元](src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSaga.java#L75-L95)

全文：[TransferProcessingSaga.java](完成形/返金まで追う送金サーガ/TransferProcessingSaga.java)

```java
    @SagaEventHandler(associationProperty = "transferId")
    public void on(AccountCreditFailedEvent event) {
        // 入金が失敗したので、引き落とし済みなら返金し、その記録を待つ
        if (sourceDebited) {
            creditFailureReason = event.reason();
            commandGateway.send(new RefundAccountCommand(
                sourceAccountId, amount, transferId));
            return;
        }
        commandGateway.send(new FailTransferCommand(
            transferId, "入金失敗: " + event.reason()));
        SagaLifecycle.end();
    }

    @SagaEventHandler(associationProperty = "transferId")
    public void on(AccountRefundedEvent event) {
        // 返金の記録を受けて送金失敗を確定
        commandGateway.send(new FailTransferCommand(
            transferId, "入金失敗: " + creditFailureReason));
        SagaLifecycle.end();
    }
```

| 行 | CQRS / ES として読む |
|---|---|
| 75–83 | 口座で起きた事実を `transferId` で進行中の送金に届ける。引き落とし済みなら理由を保持し、送金元に返金を依頼して待つ。 |
| 84–87 | 引き落とし済みの記録がない分岐では、送金失敗をそのまま依頼してサーガを終了する。 |
| 89–95 | 返金された事実を受け取ってから、保持した理由を添えて送金集約へ失敗の記録を依頼する。 |

【独自例】[Go の `TransferBook.Step`](go/transfer.go) の `creditFailed` と `refunded` の分岐。返金は送金元を再度更新する操作で、ログに引き落としと返金が残る。

【公式】同じ補償でも、注文では [`_32/OrderProcessingSaga`](src/main/java/org/example/cqrsesbooksamples/chapter04/_32/OrderProcessingSaga.java#L43-L85) が確保の成功ごとに次の明細へ進み、途中で失敗すれば確保済みの分を解放する。[`_33/OrderProcessingSaga`](src/main/java/org/example/cqrsesbooksamples/chapter04/_33/OrderProcessingSaga.java#L34-L100) は全明細を先に依頼し、`orderId` で応答を集める。複数の応答を同時に待てるため、後から届く成功分も含めて解放対象を確定できるよう、応答の残数と明細ごとの結果を持つ。この二例はいずれも解放コマンドを送った後に注文取消を指示する。返金イベントを待つ送金サーガとは、補償の完了を待つ位置が異なる。

## 5. 実際の値で追う

### 評価の集約を分けると、どの操作が競合するか【独自例】

`doc-1` に `u-1` と `u-2` が未評価の状態から評価する。Go 版の版番号は保存済みイベントの件数で、最初は `0`。

| 操作 | 【公式】対応するメソッド | 【独自例】同じ文書にまとめる | 【独自例】利用者ごとに分ける |
|---|---|---|---|
| 二人が読み込む | `HelpfulAggregateAdapter.handle` の対象解決 | 共通の版 `0` を読む | `LoadHelpful` で各自の版 `0` を読む |
| `u-1` の評価を保存 | `Helpful.create` → `HelpfulAggregateAdapter.on` | `SaveToggle(0, "u-1")` で文書の版が `1` | `Toggle` → `Save` で `(doc-1, u-1)` が版 `1` |
| `u-2` の評価を保存 | 同上。別の `HelpfulId` を使う | `SaveToggle(0, "u-2")` は `ErrConflict` | `(doc-1, u-2)` も版 `1`。同じ `u-1` の古い版からの保存は `ErrConflict` |
| 件数を読む | `DocumentViewProjection.on` → `DocumentQueryHandler.handle` | 現在状態に二人目の変更は未反映 | `Count` は `0`、`CatchUp` の後は `2` |
| `u-1` が二度解除する | `Helpful.unmark` | — | 一度目を保存して版 `2`、二度目は `ErrAlreadyUnmarked`。投影後の件数は `1` |

### 入金に失敗した送金は、返金を記録してから失敗になる【独自例】

`tx-1` は `a-1`（残高 `100` 円）から `a-2`（残高 `20` 円）へ `30` 円を送る。`a-2` が閉鎖済みという設定で失敗を作る。

| 一手 | 【公式】次の指示を出す入口 | 【独自例】Go が記録する事実 | 残高 `a-1 / a-2` |
|---|---|---|---|
| `Register` | `TransferProcessingSaga.on(TransferRegisteredEvent)` が引き落としを依頼 | `registered` | `100 / 20` |
| `Step` 1 | `on(AccountDebitedEvent)` が入金を依頼 | `debited` | `70 / 20` |
| `Step` 2 | `on(AccountCreditFailedEvent)` が返金を依頼 | `credit_failed` | `70 / 20` |
| `Step` 3 | `on(AccountRefundedEvent)` が送金失敗を依頼 | `refunded` | `100 / 20` |
| `Step` 4 | `Transfer` が失敗を記録 | `failed` | `100 / 20` |

【公式】口座例の `Account.credit` は成功イベントを返す。残高不足の場合の `Account.debit` は失敗イベントを返し、`applyEvent` はその事実を受けても残高を変えない。口座の状態変化と、送金サーガが次を判断するために必要な事実は別である。入金失敗の分岐はサーガとそのテストで確認できる。上の閉鎖済み口座はその分岐を動かすための独自条件である。[Account](src/main/java/org/example/cqrsesbooksamples/chapter04/_39/Account.java)、[TransferProcessingSagaTest](src/test/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSagaTest.java)。

## 6. Axon の自動処理と Go の明示処理の対応表

| 【公式】Axon が担当 | 【独自例】Go で見える箇所 |
|---|---|
| 宛先の集約を探し、イベントを読んで復元 | `LoadHelpful` が複合キーで列を読み、`apply` を通す |
| 新しいイベントを集約に反映し、イベントストアへ追記 | `Toggle` / `Unmark` → `raise` → `apply`。`Save` が期待版を照合して追記 |
| イベントプロセッサが投影に配送 | `HelpfulProjection.CatchUp` が保存順に読み、カーソルを更新 |
| 関連 ID でサーガに配送 | `TransferBook.Step` が送金 ID の直近の事実を見て、一手を実行 |

## 7. Go 実装の解説【独自例】

- [評価](go/helpful.go)の呼び出し側は `LoadHelpful → Unmark → Save` と進む。判断と反映は同じ `Helpful` にあり、呼び出し側が反映を指示する必要はない。復元は `apply` を直接使うため、二重解除を拒否する規則を再実行しない。
- [送金](go/transfer.go)では、口座残高は現在状態から読み、進行は送金ごとの記録を参照する。評価のように履歴から集約を復元する方式と、現在状態を読み書きして事実も記録に残す方式を同じ教材で比べられる。
- [テスト](go/chapter_test.go)は二人分の版と集計値、送金の各時点の残高と事実列を検査する。

## 8. 動かし方【独自例】

リポジトリのルートで実行する。

```bash
go test ./04/... -v
go vet ./04/...
```

## 9. 失敗例と試す問い【独自例】

`TestHelpfulWriteBoundary` は別人の書き込みでも同じ文書の古い版では拒否されることと、集約を分けても同じ利用者の古い版は拒否されることを示す。`TestTransfer` は入金失敗時に返金前の時点で残高が `70 / 20` 円と観測されることを確かめる。

1. `TestHelpfulWriteBoundary` の二人目を `u-1` に置き換えると、どの保存が競合するか。
2. `HelpfulProjection.CatchUp` を呼ばずに `Count` を読むと、保存の成功と表示はどうずれるか。
3. `creditFailed` の後に直接 `failed` を記録するよう変えると、どの手で残高の期待値が崩れるか。

## 10. 簡略化と限界【独自例】

評価の投影は、文書が用意済みという前提で件数だけを持つ。比較用の文書と送金は単一ワーカーで進める。送金の口座更新と事実の記録は同じメモリ内だけで完結し、停止すると消える。

本番では一口座の状態更新と事実の記録を永続化し、送金 ID と操作の組で再配信を識別する。補償の失敗やタイムアウトに対する再試行・照合も要る。入金の成功後に送金完了コマンドが失敗する場合も設計対象になる。

## 11. 抜けの点検【公式】

| 範囲 | 確認したディレクトリと扱い |
|---|---|
| `src/main/java` の章パッケージ | 直下、`_01`、`_09`、`_11`、`_20`、`_22`、`_27`、`_28`、`_29`、`_32`、`_33`、`_34`、`_36`、`_37`、`_39`、`_40` を第2節で扱った。`_37/commands` の [RefundAccountCommand](src/main/java/org/example/cqrsesbooksamples/chapter04/_37/commands/RefundAccountCommand.java) と `_37/events` の [AccountRefundedEvent](src/main/java/org/example/cqrsesbooksamples/chapter04/_37/events/AccountRefundedEvent.java) は第5節の返金の指示と事実に当たる。 |
| 深掘りの範囲 | `_01`、`_09`、`_11`、`_20`、`_27`、`_28`、`_32`、`_33`、`_34`、`_37`、`_40` は第4節で読んだ。`_22` は `_20` と同じく判断と反映を分ける在庫の小例、`_29` は注文サーガの宛先、`_36` は `_34` と同じ責務分担の補助例として第2節に置いた。`_39` は第5節で Go の現在状態保存との違いも読める。 |
| `src/test/java` の章パッケージ | 直下、`_01`、`_09`、`_11`、`_15`、`_20`、`_22`、`_27`、`_28`、`_32`、`_33`、`_34`、`_36`、`_37`、`_39`、`_40` を第2節で扱った。 |
| `src/main/resources`、`META-INF`、`META-INF/spring` | プロセッサなどの起動設定。集約の判断と補償の説明では個別設定の解説を省いた。 |
| `snippets` | テーブル定義と照会 SQL を第2節の `_15` で扱った。 |
