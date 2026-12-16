# 第8章の Java 完成形

在庫の判断、注文の進行、決済連携、照会を読む例が六つあります。迷ったら「注文作成から状態照会まで」で全体を追い、期限や補償の判断は「決済と期限を待つサーガ」で読んでください。

| テーマ | 答える問い | 最初に読むファイル | 選んだ理由と他のテーマとの違い |
| --- | --- | --- | --- |
| [注文作成から状態照会まで](注文作成から状態照会まで/) | 注文を作成してから、完了の状態を照会できるまで何が動きますか。 | [OrderAggregate.java](注文作成から状態照会まで/OrderAggregate.java) | 集約・ポリシー・投影・照会・デッドレターキューを結合テストがつなぎます。 |
| [決済と期限を待つサーガ](決済と期限を待つサーガ/) | 支払完了と期限通知が前後するとき、いつ出荷や取消を指示しますか。 | [OrderProcessSaga.java](決済と期限を待つサーガ/OrderProcessSaga.java) | 第8講の中心例です。注文ごとに支払済みかを覚え、期限と照合します。 |
| [事実ごとに次を決めるポリシー](事実ごとに次を決めるポリシー/) | 進行を覚える必要がないとき、事実をどう次の依頼につなぎますか。 | [OrderFulfillmentPolicy.java](事実ごとに次を決めるポリシー/OrderFulfillmentPolicy.java) | 支払いと在庫の事実それぞれに反応する例です。 |
| [注文概要への投影](注文概要への投影/) | 支払済みと出荷済みを、画面向けの状態にどう反映しますか。 | [OrderSummaryProjection.java](注文概要への投影/OrderSummaryProjection.java) | 第8講で扱う独立例です。支払いと出荷の事実を別々に反映します。 |
| [在庫集約の判断と反映](在庫集約の判断と反映/) | 在庫を増減できるかの判断と、イベントから状態を戻す処理をどこで行いますか。 | [ProductInventoryAggregate.java](在庫集約の判断と反映/ProductInventoryAggregate.java) | 在庫を変更できる条件と、確定した増減の反映を一つの集約で読めます。 |
| [外部決済への翻訳](外部決済への翻訳/) | 注文の決済依頼と外部 API の応答を、境界の両側でどう翻訳しますか。 | [PaymentServiceAdapter.java](外部決済への翻訳/PaymentServiceAdapter.java) | 外部決済用の形式への変換と、成功・接続失敗・タイムアウトの扱いまで読めます。 |

## 注文作成から状態照会まで

結合テストが注文作成コマンドを送り、集約が出す事実でポリシーが次のコマンドを送ります。照会も結合テストから呼びます。外部決済 API や HTTP 入口はこの構成にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [OrderAggregate.java](注文作成から状態照会まで/OrderAggregate.java) | コマンドを受け、注文作成・決済処理済み・注文完了の事実を発行します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderAggregate.java) |
| 2 | [CreateOrderCommand.java](注文作成から状態照会まで/CreateOrderCommand.java) | 注文 ID と金額で注文の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/CreateOrderCommand.java) |
| 3 | [OrderCreatedEvent.java](注文作成から状態照会まで/OrderCreatedEvent.java) | 注文が作成された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderCreatedEvent.java) |
| 4 | [OrderFlowPolicy.java](注文作成から状態照会まで/OrderFlowPolicy.java) | 注文作成から決済処理、決済処理済みから注文完了を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderFlowPolicy.java) |
| 5 | [ProcessPaymentCommand.java](注文作成から状態照会まで/ProcessPaymentCommand.java) | 注文の決済処理を集約へ依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/ProcessPaymentCommand.java) |
| 6 | [PaymentProcessedEvent.java](注文作成から状態照会まで/PaymentProcessedEvent.java) | 注文の決済が処理された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/PaymentProcessedEvent.java) |
| 7 | [CompleteOrderCommand.java](注文作成から状態照会まで/CompleteOrderCommand.java) | 注文の完了を集約へ依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/CompleteOrderCommand.java) |
| 8 | [OrderCompletedEvent.java](注文作成から状態照会まで/OrderCompletedEvent.java) | 注文が完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderCompletedEvent.java) |
| 9 | [OrderProjection.java](注文作成から状態照会まで/OrderProjection.java) | 注文作成と完了を記録し、照会に状態を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderProjection.java) |
| 10 | [OrderStatusEntry.java](注文作成から状態照会まで/OrderStatusEntry.java) | 注文 ID ごとの照会用の状態を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderStatusEntry.java) |
| 11 | [OrderStatusRepository.java](注文作成から状態照会まで/OrderStatusRepository.java) | 注文の照会用の行を保存・取得します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderStatusRepository.java) |
| 12 | [GetOrderStatusQuery.java](注文作成から状態照会まで/GetOrderStatusQuery.java) | 注文 ID で注文の状態を問い合わせます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/GetOrderStatusQuery.java) |
| 13 | [OrderStatus.java](注文作成から状態照会まで/OrderStatus.java) | 注文の照会結果を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/OrderStatus.java) |
| 14 | [AxonConfig.java](注文作成から状態照会まで/AxonConfig.java) | 投影に失敗したイベントを隔離するデッドレターキューを設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_21/AxonConfig.java) |
| 15 | [PooledProcessorDefaultConfig.java](注文作成から状態照会まで/PooledProcessorDefaultConfig.java) | ストリーミング型の既定と例外伝播を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/PooledProcessorDefaultConfig.java) |

関連するテスト・設定の原典

- [集約・投影と JPA を組み合わせる起動構成](../src/test/java/org/example/cqrsesbooksamples/chapter08/_21/Chapter08_21TestApplication.java)
- [完了・照会・失敗隔離を検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_21/OrderProcessIntegrationTest.java)
- [既定のプロセッサを取り込む設定](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [シリアライザ設定](../src/main/resources/application.properties)

## 決済と期限を待つサーガ

サーガの部分例です。期限イベントはサーガが予約します。それ以外の入力イベントの発行元と、決済・出荷・取消・在庫解放・失敗通知のコマンドの受け手は原典にありません。支払時刻の比較やサーガ終了後の返金も、この例にはありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [OrderProcessSaga.java](決済と期限を待つサーガ/OrderProcessSaga.java) | 注文ごとに支払済みかを覚え、決済・出荷・取消・補償を指示します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/OrderProcessSaga.java) |
| 2 | [OrderCreatedEvent.java](決済と期限を待つサーガ/OrderCreatedEvent.java) | 決済と期限の監視を始める契機です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/OrderCreatedEvent.java) |
| 3 | [ProcessPaymentCommand.java](決済と期限を待つサーガ/ProcessPaymentCommand.java) | 注文の決済を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/ProcessPaymentCommand.java) |
| 4 | [PaymentCompletedEvent.java](決済と期限を待つサーガ/PaymentCompletedEvent.java) | 注文の支払いが完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/PaymentCompletedEvent.java) |
| 5 | [ShipOrderCommand.java](決済と期限を待つサーガ/ShipOrderCommand.java) | 支払いの完了後、注文の出荷を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/ShipOrderCommand.java) |
| 6 | [OrderShippedEvent.java](決済と期限を待つサーガ/OrderShippedEvent.java) | 注文が出荷され、サーガを終えられる事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/OrderShippedEvent.java) |
| 7 | [OrderPaymentDeadlineExpired.java](決済と期限を待つサーガ/OrderPaymentDeadlineExpired.java) | 未払いかを見直す契機となる期限イベントです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/OrderPaymentDeadlineExpired.java) |
| 8 | [CancelOrderCommand.java](決済と期限を待つサーガ/CancelOrderCommand.java) | 未払いの注文の取消を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/CancelOrderCommand.java) |
| 9 | [PaymentFailedEvent.java](決済と期限を待つサーガ/PaymentFailedEvent.java) | 決済が失敗した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/PaymentFailedEvent.java) |
| 10 | [ReleaseInventoryCommand.java](決済と期限を待つサーガ/ReleaseInventoryCommand.java) | 決済失敗に伴い在庫の解放を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/ReleaseInventoryCommand.java) |
| 11 | [NotifyCustomerOfFailureCommand.java](決済と期限を待つサーガ/NotifyCustomerOfFailureCommand.java) | 決済失敗を顧客へ通知するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_11/NotifyCustomerOfFailureCommand.java) |

関連するテスト・設定の原典

- [期限、支払済み、出荷完了、失敗時の補償を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_11/OrderProcessSagaTest.java)

## 事実ごとに次を決めるポリシー

ポリシーの部分例です。支払済みは出荷開始へ、在庫確保は顧客通知へつなぎます。入力イベントの発行元とコマンドの受け手は原典にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [OrderFulfillmentPolicy.java](事実ごとに次を決めるポリシー/OrderFulfillmentPolicy.java) | 支払済みと在庫確保から、それぞれのコマンドを送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_07/OrderFulfillmentPolicy.java) |
| 2 | [OrderPaidEvent.java](事実ごとに次を決めるポリシー/OrderPaidEvent.java) | 注文の支払いが済んだ事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_07/OrderPaidEvent.java) |
| 3 | [InitiateShipmentCommand.java](事実ごとに次を決めるポリシー/InitiateShipmentCommand.java) | 出荷を開始するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_07/InitiateShipmentCommand.java) |
| 4 | [InventoryReservedEvent.java](事実ごとに次を決めるポリシー/InventoryReservedEvent.java) | 注文の在庫が確保された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_07/InventoryReservedEvent.java) |
| 5 | [NotifyCustomerCommand.java](事実ごとに次を決めるポリシー/NotifyCustomerCommand.java) | 在庫確保を受け、顧客への通知を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_07/NotifyCustomerCommand.java) |

関連するテスト・設定の原典

- [支払済みから出荷開始を指示することを検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_07/OrderFulfillmentPolicyTest.java)

## 注文概要への投影

投影の部分例です。三つのイベントの発行元と、概要を公開する照会ハンドラは原典にありません。サーガや結合例の同名イベントは別の型です。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [OrderSummaryProjection.java](注文概要への投影/OrderSummaryProjection.java) | 注文作成、支払完了、出荷済みの事実を注文概要へ反映します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryProjection.java) |
| 2 | [OrderCreatedEvent.java](注文概要への投影/OrderCreatedEvent.java) | 注文 ID と金額で注文概要を作る契機です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderCreatedEvent.java) |
| 3 | [PaymentCompletedEvent.java](注文概要への投影/PaymentCompletedEvent.java) | 注文概要を支払済みに進める事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_15/PaymentCompletedEvent.java) |
| 4 | [OrderShippedEvent.java](注文概要への投影/OrderShippedEvent.java) | 注文概要を出荷済みに進める事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderShippedEvent.java) |
| 5 | [OrderSummary.java](注文概要への投影/OrderSummary.java) | 金額と状態を持つ注文概要のリードモデルです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummary.java) |
| 6 | [OrderStatus.java](注文概要への投影/OrderStatus.java) | 注文概要に表示する状態を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderStatus.java) |
| 7 | [OrderSummaryRepository.java](注文概要への投影/OrderSummaryRepository.java) | 注文概要を取得・保存します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryRepository.java) |

関連するテスト・設定の原典

- [イベントごとの行の更新を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryProjectionTest.java)
- [注文概要の保存を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_15/OrderSummaryPersistenceTest.java)

## 在庫集約の判断と反映

在庫集約の独立した例です。追加・取出しのコマンドを検査し、成立した増減を発行して在庫数に反映します。コマンドを送るアプリ側の入口と、確定した増減を受けて照会へ投影する購読先は原典にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [ProductInventoryAggregate.java](在庫集約の判断と反映/ProductInventoryAggregate.java) | 在庫の増減の可否を判断し、増減イベントを適用して状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_01/ProductInventoryAggregate.java) |
| 2 | [AddInventoryCommand.java](在庫集約の判断と反映/AddInventoryCommand.java) | 商品の在庫を指定数だけ追加するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_01/AddInventoryCommand.java) |
| 3 | [InventoryAddedEvent.java](在庫集約の判断と反映/InventoryAddedEvent.java) | 商品の在庫が増えた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_01/InventoryAddedEvent.java) |
| 4 | [RemoveInventoryCommand.java](在庫集約の判断と反映/RemoveInventoryCommand.java) | 商品の在庫を指定数だけ取り出すよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_01/RemoveInventoryCommand.java) |
| 5 | [InventoryRemovedEvent.java](在庫集約の判断と反映/InventoryRemovedEvent.java) | 商品の在庫が減った事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_01/InventoryRemovedEvent.java) |

関連するテスト・設定の原典

- [在庫の増減、負数の拒否、履歴を使った判断を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_01/ProductInventoryAggregateTest.java)

## 外部決済への翻訳

決済連携の独立した例です。コマンドを外部 API のリクエストに変え、応答や通信失敗を決済結果として返します。コマンドの送り手と、応答から注文側のイベントを発行する処理は原典にありません。期限を待つサーガが送る決済コマンドとは別の型です。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [PaymentServiceAdapter.java](外部決済への翻訳/PaymentServiceAdapter.java) | 決済コマンドを外部 API の依頼に変換し、その結果を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentServiceAdapter.java) |
| 2 | [ProcessPaymentCommand.java](外部決済への翻訳/ProcessPaymentCommand.java) | 注文 ID と金額で決済を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_18/ProcessPaymentCommand.java) |
| 3 | [PaymentRequest.java](外部決済への翻訳/PaymentRequest.java) | 決済 API へ送る注文参照と金額を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentRequest.java) |
| 4 | [PaymentGateway.java](外部決済への翻訳/PaymentGateway.java) | 決済 API を呼び出し、応答や通信失敗を内側の結果に変換します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentGateway.java) |
| 5 | [PaymentResult.java](外部決済への翻訳/PaymentResult.java) | 決済の成否・取引 ID・失敗理由を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentResult.java) |

関連するテスト・設定の原典

- [コマンドから外部形式への変換を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_18/PaymentServiceAdapterTest.java)
- [模擬 API で応答と接続失敗・タイムアウトを検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter08/_19/PaymentGatewayIntegrationTest.java)

## 番号ごとの掲載範囲

| 番号 | 掲載範囲と理由 |
| --- | --- |
| `_01` | 採用。在庫集約の増減の判断と、確定したイベントの反映を読む独立例です。 |
| `_05` | 未掲載。第3章のアップキャスタを対象にしたテストです。 |
| `_07` | 採用。支払済みと在庫確保から次のコマンドを送ります。同番号のカード決済テストは第7章のコードを対象にします。 |
| `_09` | 未掲載。注文ポリシーに batchId の伝搬を加えた部分例です。 |
| `_11` | 採用。決済結果・期限・出荷を待つサーガです。 |
| `_15` | 採用。注文概要への投影を示します。 |
| `_18` | 採用。決済コマンドと外部決済 API の入出力を翻訳する独立例です。 |
| `_19` | テストのみ。外部決済 API の成功と失敗の変換を検査します。 |
| `_21` | 採用。書き込み、非同期の進行、照会、失敗した投影の隔離を結合テストでつなぎます。 |

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` の側です。
