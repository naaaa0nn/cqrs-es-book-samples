# 第3章 Java の完成形

十二のテーマを掲載しています。投影を作り直すときに照会先をどう用意するか知りたい場合は、新旧投影の並行稼働から読んでください。

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` 側です。

| テーマ | 答える問い | 最初に読むファイル | この例で追える範囲 |
| --- | --- | --- | --- |
| [新旧投影の並行稼働](新旧投影の並行稼働/) | 同じ履歴を使う新旧の投影を並べ、どちらへ照会を向けますか。 | [UserProjectionV2.java](新旧投影の並行稼働/UserProjectionV2.java) | 二つの投影、保存先、照会ハンドラを一緒に読めます。 |
| [集約のスナップショット](集約のスナップショット/) | 商品集約の復元を短くするため、どこでスナップショットの作成を決めますか。 | [ProductAggregate.java](集約のスナップショット/ProductAggregate.java) | 講義で扱うイベント件数によるトリガーを、集約と実際の保存を検査するテストで追えます。 |
| [現用と保管に分けたイベントストア](現用と保管に分けたイベントストア/) | 古い履歴を別の保存先に移しても、集約の履歴をどう読み続けますか。 | [AxonConfig.java](現用と保管に分けたイベントストア/AxonConfig.java) | 現用と保管の配線、移動、保存先をまたぐ読み出しをそろえて追えます。 |
| [保存済みイベントの形式変換](保存済みイベントの形式変換/) | 古い JSON を読み出すとき、形式をどの順で現在の形に合わせますか。 | [UserRegisteredEventUpcaster.java](保存済みイベントの形式変換/UserRegisteredEventUpcaster.java) | JSON を更新する一段・二段の経路と、リビジョンだけを進める別のチェーンを読めます。 |
| [重複配信で二重加算しない注文集計](重複配信で二重加算しない注文集計/) | 同じ注文イベントを受け直しても月間の件数と金額を増やさないには、何を記録しますか。 | [IdempotentOrderSummaryProjection.java](重複配信で二重加算しない注文集計/IdempotentOrderSummaryProjection.java) | 加算を伴う投影で、処理済み ID の確認、加算、処理済みの記録を追えます。 |
| [投影を指定位置から再生](投影を指定位置から再生/) | 特定の処理グループを、どの位置から再生し直すよう指示しますか。 | [ProjectionAdminController.java](投影を指定位置から再生/ProjectionAdminController.java) | 管理 API の停止・位置のリセット・再開と、再びイベントを受ける投影を読めます。 |
| [セグメントの分割・統合・解放](セグメントの分割・統合・解放/) | 処理の担当範囲をどう分割・統合し、所有中の担当をどう手放しますか。 | [SegmentManagementController.java](セグメントの分割・統合・解放/SegmentManagementController.java) | 指定位置へ戻すリセットとは別に、セグメントを管理する三つの操作を一つの API で追えます。 |
| [投影結果と処理位置の進行](投影結果と処理位置の進行/) | 処理の成功後に、投影結果と再開位置がそろって進んだことをどう確かめますか。 | [TokenAndReadModelUpdateTest.java](投影結果と処理位置の進行/TokenAndReadModelUpdateTest.java) | イベントの発行、メモリへの保存、プロセッサの位置の観察をたどれます。 |
| [失敗したイベントの再試行](失敗したイベントの再試行/) | 投影が失敗したとき、次のイベントへ飛ばずに同じイベントから再開することをどう確かめますか。 | [TokenAdvanceOnSuccessTest.java](失敗したイベントの再試行/TokenAdvanceOnSuccessTest.java) | 失敗を伝える設定、初回だけ失敗する購読先、再試行の観察がそろうテスト内実装です。 |
| [注文通知のべき等性キー](注文通知のべき等性キー/) | 外部通知を再試行したときに同じ依頼だと伝えるには何を渡しますか。 | [OrderNotificationHandler.java](注文通知のべき等性キー/OrderNotificationHandler.java) | 注文 ID を外部 API へ渡す処理を、投影の二重加算対策とは独立して読めます。 |
| [個人情報を別に保管](個人情報を別に保管/) | ユーザの履歴を残しながら、どのデータを別に訂正・削除できますか。 | [UsersController.java](個人情報を別に保管/UsersController.java) | 登録時の別保管から、参照 ID による照会・訂正・削除までを追えます。 |
| [個人情報の暗号化と鍵の消去](個人情報の暗号化と鍵の消去/) | 暗号文を履歴に残したまま、個人情報を読めなくするには何を消しますか。 | [UserAggregateAdapter.java](個人情報の暗号化と鍵の消去/UserAggregateAdapter.java) | 登録時に集約が暗号化し、鍵の削除後は復号できないことを原典テストで追えます。 |

## 新旧投影の並行稼働

独立した例です。登録イベントの発行とクエリの送信はテストが担います。稼働中の設定切替や、新版が全件の再生を終えたかの判定は扱いません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [UserProjectionV2.java](新旧投影の並行稼働/UserProjectionV2.java) | 登録イベントを購読し、氏名と登録日時を含む新版の読み取り行を作ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserProjectionV2.java) |
| 2 | [UserRegisteredEvent.java](新旧投影の並行稼働/UserRegisteredEvent.java) | 新旧の投影が共通で受け取る登録の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserRegisteredEvent.java) |
| 3 | [UserReadModelV2.java](新旧投影の並行稼働/UserReadModelV2.java) | 氏名と登録日時を持つ新版の読み取り行です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserReadModelV2.java) |
| 4 | [UserReadModelV2Repository.java](新旧投影の並行稼働/UserReadModelV2Repository.java) | 新版の読み取り行を保存・取得します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserReadModelV2Repository.java) |
| 5 | [UserProjectionV1.java](新旧投影の並行稼働/UserProjectionV1.java) | 同じ登録イベントを購読し、旧版の読み取り行を作ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserProjectionV1.java) |
| 6 | [UserReadModelV1.java](新旧投影の並行稼働/UserReadModelV1.java) | 従来の名前を保持する旧版の読み取り行です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserReadModelV1.java) |
| 7 | [UserReadModelV1Repository.java](新旧投影の並行稼働/UserReadModelV1Repository.java) | 旧版の読み取り行を保存・取得します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserReadModelV1Repository.java) |
| 8 | [GetUserQuery.java](新旧投影の並行稼働/GetUserQuery.java) | ユーザ ID を指定して読み取りモデルを照会します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/GetUserQuery.java) |
| 9 | [UserQueryHandlerV2.java](新旧投影の並行稼働/UserQueryHandlerV2.java) | 新版が有効なとき、新版の読み取り行から応答を組み立てます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserQueryHandlerV2.java) |
| 10 | [UserQueryHandlerV1.java](新旧投影の並行稼働/UserQueryHandlerV1.java) | 旧版が有効なとき、旧版の読み取り行から応答を組み立てます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserQueryHandlerV1.java) |
| 11 | [UserSummary.java](新旧投影の並行稼働/UserSummary.java) | 選択した読み取り側からユーザ ID と名前を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_04/UserSummary.java) |

- 二つの行ができ、新版を選ぶ設定で新版へ照会できることを確かめます。 [新旧投影のテストと設定](../src/test/java/org/example/cqrsesbooksamples/chapter03/_04/BlueGreenProjectionTest.java)

## 集約のスナップショット

独立した集約復元の例です。コマンドの送り手はテストにあり、集約外の購読先や照会の実装はありません。集約の「削除済み（旧 3.1）」は旧番号の例であることを示す原典の注記です。現存する集約と設定をテストが使用します。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [ProductAggregate.java](集約のスナップショット/ProductAggregate.java) | 商品作成と在庫更新のイベントから判断用の状態を復元し、スナップショットのトリガーを指定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_01/ProductAggregate.java) |
| 2 | [CreateProductCommand.java](集約のスナップショット/CreateProductCommand.java) | 初期在庫などを渡し、商品集約の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_01/CreateProductCommand.java) |
| 3 | [ProductCreatedEvent.java](集約のスナップショット/ProductCreatedEvent.java) | 集約の初期状態に必要な商品情報と在庫を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_01/ProductCreatedEvent.java) |
| 4 | [UpdateStockCommand.java](集約のスナップショット/UpdateStockCommand.java) | 指定した商品の在庫数の増減を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_01/UpdateStockCommand.java) |
| 5 | [StockUpdatedEvent.java](集約のスナップショット/StockUpdatedEvent.java) | 集約に反映する在庫数の増減を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_01/StockUpdatedEvent.java) |
| 6 | [ProductStatus.java](集約のスナップショット/ProductStatus.java) | 在庫イベントの反映で変わる商品の状態です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_01/ProductStatus.java) |
| 7 | [AxonConfig.java](集約のスナップショット/AxonConfig.java) | イベント件数を基準にスナップショットを生成するトリガーを登録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_01/AxonConfig.java) |

- コマンドを送ってスナップショット行を確認し、その後もコマンドを処理できることを確かめます。 [スナップショットのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_01/SnapshotIntegrationTest.java)

## 現用と保管に分けたイベントストア

独立したストレージの例です。テストはイベントを直接用意します。業務コマンドからイベントを発行する集約や投影の購読先、手動実行を受ける管理 API はありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [AxonConfig.java](現用と保管に分けたイベントストア/AxonConfig.java) | 二つの JDBC エンジンを現用と保管に割り当て、イベントストアを組み立てます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_16/AxonConfig.java) |
| 2 | [EventArchiver.java](現用と保管に分けたイベントストア/EventArchiver.java) | 定期実行または手動の呼び出しで古い履歴の移動を開始します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_16/EventArchiver.java) |
| 3 | [TieredEventStorageEngine.java](現用と保管に分けたイベントストア/TieredEventStorageEngine.java) | 現用へ追記し、保管された履歴も読み出せるようにし、古いイベントの移動を担います。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_16/TieredEventStorageEngine.java) |

- 二つの H2 を使って履歴の移動と読み出しを確かめます。 [二層ストレージのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_16/TieredStorageTest.java)
- 現用・保管の接続とアーカイブ処理の設定を参照できます。 [保存先の構成](../src/main/resources/application.yml)

## 保存済みイベントの形式変換

独立した部分例です。JSON を変える `_21` には、一段変換と、設定が登録する二段変換があります。リビジョンだけを進める `_30` は別のチェーンです。変換の入力はテストが用意し、変換後の結果を購読するハンドラはありません。

`UserRegisteredEvent（変換前）.java` と `UserRegisteredEvent.java` は、原典では別パッケージにある同名の `UserRegisteredEvent` です。変換前のファイル名に区別を添えています。二つは JSON の形式見本で、変換コードは型名とリビジョンを使って変換対象を判定します。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [UserRegisteredEventUpcaster.java](保存済みイベントの形式変換/UserRegisteredEventUpcaster.java) | 一段で 1.0 から 2.0 に変換し、項目名を変えて誕生日の仮値を足します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventUpcaster.java) |
| 2 | [UserRegisteredEvent（変換前）.java](保存済みイベントの形式変換/UserRegisteredEvent（変換前）.java) | 1.0 の JSON で使う項目を表す変換前の型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_21/v1/UserRegisteredEvent.java) |
| 3 | [UserRegisteredEvent.java](保存済みイベントの形式変換/UserRegisteredEvent.java) | 2.0 の JSON が持つ名前変更後の項目と誕生日を表す変換先の型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_21/v2/UserRegisteredEvent.java) |
| 4 | [UpcasterConfiguration.java](保存済みイベントの形式変換/UpcasterConfiguration.java) | 二段に分けて変換する場合のチェーンと適用順を登録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UpcasterConfiguration.java) |
| 5 | [UserRegisteredEventV1ToV1_1Upcaster.java](保存済みイベントの形式変換/UserRegisteredEventV1ToV1_1Upcaster.java) | 二段変換の最初に、JSON を保ったままリビジョンを 1.1 に進めます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventV1ToV1_1Upcaster.java) |
| 6 | [UserRegisteredEventV1_1ToV2Upcaster.java](保存済みイベントの形式変換/UserRegisteredEventV1_1ToV2Upcaster.java) | 二段変換の次に、JSON の項目名と誕生日を変換し 2.0 に進めます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventV1_1ToV2Upcaster.java) |
| 7 | [UserRegisteredEventUpcasterToV1.java](保存済みイベントの形式変換/UserRegisteredEventUpcasterToV1.java) | リビジョンのない旧イベントを対象にし、JSON を保ってリビジョンを 1 に進めます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_30/UserRegisteredEventUpcasterToV1.java) |
| 8 | [UserRegisteredEventUpcasterV1ToV2.java](保存済みイベントの形式変換/UserRegisteredEventUpcasterV1ToV2.java) | リビジョン 1 のイベントを対象にし、JSON を保ってリビジョンを 2 に進めます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_30/UserRegisteredEventUpcasterV1ToV2.java) |

- 同じ旧 JSON からそれぞれの経路でリビジョン 2.0 を得ます。 [一段変換と二段変換のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_21/UserRegisteredEventUpcasterTest.java)
- JSON の内容を保つ別のチェーンの適用順を確かめます。 [リビジョンだけを変える例](../src/test/java/org/example/cqrsesbooksamples/chapter03/_30/OrderedUpcasterChainTest.java)

## 重複配信で二重加算しない注文集計

独立した購読側の部分例です。テストがイベントを渡し、保存先をメモリで実装します。業務用の発行元と照会の入口はありません。テストは逐次の再配信を扱い、並行処理や二つの保存の原子性は確かめていません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [IdempotentOrderSummaryProjection.java](重複配信で二重加算しない注文集計/IdempotentOrderSummaryProjection.java) | 処理済み ID の注文を飛ばし、未処理なら月別集計を保存して ID を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_66/IdempotentOrderSummaryProjection.java) |
| 2 | [OrderPlacedEvent.java](重複配信で二重加算しない注文集計/OrderPlacedEvent.java) | 処理済みかを判定するイベント ID と、集計月・金額を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_66/OrderPlacedEvent.java) |
| 3 | [ProcessedEventRepository.java](重複配信で二重加算しない注文集計/ProcessedEventRepository.java) | イベント ID の処理済み判定と記録の保存先を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_66/ProcessedEventRepository.java) |
| 4 | [OrderSummaryRepository.java](重複配信で二重加算しない注文集計/OrderSummaryRepository.java) | 月別の読み取り集計を取得・保存する口です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_66/OrderSummaryRepository.java) |
| 5 | [OrderSummary.java](重複配信で二重加算しない注文集計/OrderSummary.java) | 注文の累計件数と金額を持つ読み取りモデルです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_66/OrderSummary.java) |
| 6 | [ProcessedEvent.java](重複配信で二重加算しない注文集計/ProcessedEvent.java) | 投影が処理したイベント ID を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_66/ProcessedEvent.java) |

- 同じ ID を連続して渡しても件数と金額が一度だけ加算されることを確かめます。 [重複配信のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_66/IdempotentOrderSummaryProjectionTest.java)
- 別の例で読み取り行と処理位置の進行を観察します。 [処理成功とトークンのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_63/TokenAndReadModelUpdateTest.java)
- 失敗を伝播させる別の例で、再試行と処理位置の進行を観察します。 [失敗後の再試行のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_68/TokenAdvanceOnSuccessTest.java)

## 投影を指定位置から再生

独立した管理 API の部分例です。テストがイベントを発行し、管理エンドポイントを呼びます。計数用の投影は受けたユーザ ID を蓄積します。管理 API に読み取り行の消去や再生完了の判定はありません。投影側の消去は第2章の例で追えます。 [通知から分けた投影の再構築](../../02/完成形/README.md#通知から分けた投影の再構築)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [ProjectionAdminController.java](投影を指定位置から再生/ProjectionAdminController.java) | 処理グループを指定して停止し、与えた位置でトークンをリセットしてから再開します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_41/ProjectionAdminController.java) |
| 2 | [UserRegisteredEvent.java](投影を指定位置から再生/UserRegisteredEvent.java) | テストが発行し、再生の対象となるユーザ登録の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_41/UserRegisteredEvent.java) |
| 3 | [CountingProjection.java](投影を指定位置から再生/CountingProjection.java) | 登録イベントを購読し、処理したユーザ ID をメモリに記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_41/CountingProjection.java) |

- イベントを発行し、管理 API を呼んだ後に指定位置の次のイベントから再処理されることを確かめます。 [管理 API のテストと設定](../src/test/java/org/example/cqrsesbooksamples/chapter03/_41/ProjectionAdminControllerTest.java)

## セグメントの分割・統合・解放

独立した管理 API の部分例です。テストが API のメソッドを呼び、セグメント数と解放の応答を確かめます。投影のイベントハンドラはデモ用で、イベントの発行元や読み取り行の保存・照会の実装はありません。トークンを引き継ぐ内部の処理は Axon が担います。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [SegmentManagementController.java](セグメントの分割・統合・解放/SegmentManagementController.java) | グループとセグメントを指定し、分割・統合・解放をストリーミングプロセッサへ依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_45/SegmentManagementController.java) |
| 2 | [UserProjection.java](セグメントの分割・統合・解放/UserProjection.java) | 操作の対象になるグループを持つ、デモ用の購読先です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_45/UserProjection.java) |
| 3 | [UserRegisteredEvent.java](セグメントの分割・統合・解放/UserRegisteredEvent.java) | デモ用の投影が購読する登録の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_45/UserRegisteredEvent.java) |

- セグメントの数が分割で増え、統合で戻ることと、所有の解放に成功することを確かめます。 [セグメント操作のテストと設定](../src/test/java/org/example/cqrsesbooksamples/chapter03/_45/SegmentManagementControllerTest.java)

## 投影結果と処理位置の進行

独立した部分例です。投影結果とトークンを同時に確定するという論点に対して、このテストが観察するのは成功後に両方が進むことです。投影の保存先はテスト内のメモリ上の `Map` なので、DB の原子性や、片方の更新に失敗したときのロールバックは検証していません。イベントの発行元と結果の照会はテスト内にあります。投影の「削除済み（旧 3.61）」は旧番号の例であることを示す原典の注記です。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [TokenAndReadModelUpdateTest.java](投影結果と処理位置の進行/TokenAndReadModelUpdateTest.java) | 登録イベントを発行し、読み取り行の保存とプロセッサの位置の前進を観察します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter03/_63/TokenAndReadModelUpdateTest.java) |
| 2 | [UserRegisteredEvent.java](投影結果と処理位置の進行/UserRegisteredEvent.java) | テストが投影に届けるユーザ登録の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_63/UserRegisteredEvent.java) |
| 3 | [UserProjection.java](投影結果と処理位置の進行/UserProjection.java) | 登録イベントを購読して読み取り行を組み立て、保存を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_63/UserProjection.java) |
| 4 | [UserReadModel.java](投影結果と処理位置の進行/UserReadModel.java) | 投影結果としてユーザの ID・名前・メールを保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_63/UserReadModel.java) |
| 5 | [UserReadModelRepository.java](投影結果と処理位置の進行/UserReadModelRepository.java) | 投影の保存と検証時の照会が使う口を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_63/UserReadModelRepository.java) |
| 6 | [Chapter03_63TestApplication.java](投影結果と処理位置の進行/Chapter03_63TestApplication.java) | 検証用の構成と、読み取り行をメモリに置く保存先の実装を提供します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter03/_63/Chapter03_63TestApplication.java) |

## 失敗したイベントの再試行

独立したテスト内実装です。テストがイベントを発行し、最初の試行で例外を投げた後に同じユーザが処理されることを確かめます。投影の結果はメモリに記録します。データベースへの投影や業務側の照会の実装はありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [TokenAdvanceOnSuccessTest.java](失敗したイベントの再試行/TokenAdvanceOnSuccessTest.java) | 二件の登録イベントを順に発行し、最初の失敗後に処理が追いつくことを確かめます。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter03/_68/TokenAdvanceOnSuccessTest.java) |
| 2 | [UserRegisteredEvent.java](失敗したイベントの再試行/UserRegisteredEvent.java) | 再試行の対象になる登録の事実です。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter03/_68/UserRegisteredEvent.java) |
| 3 | [FlakyUserProjection.java](失敗したイベントの再試行/FlakyUserProjection.java) | 最初の試行で例外を発生させ、以後の成功でユーザ ID を記録します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter03/_68/FlakyUserProjection.java) |
| 4 | [Chapter03_68TestApplication.java](失敗したイベントの再試行/Chapter03_68TestApplication.java) | ハンドラの失敗がストリーミングプロセッサに伝わるように設定します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter03/_68/Chapter03_68TestApplication.java) |

## 注文通知のべき等性キー

独立した購読側の部分例です。テストがイベントを直接渡し、通知先が受け取るキーの値を確かめます。業務側でイベントを発行する実装と、実際の外部 API クライアントの実装はありません。外部での重複排除には、通知先が同じキーを同じ依頼として扱う契約が要ります。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [OrderNotificationHandler.java](注文通知のべき等性キー/OrderNotificationHandler.java) | 注文イベントを購読し、注文 ID をべき等性キーにして通知を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_67/OrderNotificationHandler.java) |
| 2 | [OrderPlacedEvent.java](注文通知のべき等性キー/OrderPlacedEvent.java) | 注文 ID と通知に必要な宛先・金額を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_67/OrderPlacedEvent.java) |
| 3 | [ExternalApiClient.java](注文通知のべき等性キー/ExternalApiClient.java) | キー・宛先・金額を通知先へ渡す口を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_67/ExternalApiClient.java) |

- 外部 API に注文 ID がキーとして渡ることを確かめます。 [通知ハンドラのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_67/OrderNotificationHandlerTest.java)

## 個人情報を別に保管

独立した例です。登録イベントと読み取り行に参照 ID と表示名を残し、メール・電話番号・住所は別の保存先で管理します。訂正や削除操作の対象は別保管した項目です。登録と削除では別保管先を操作してからコマンドを送り、両者の一体的な確定は検査していません。削除イベントを購読して読み取り行を消す処理はありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [UsersController.java](個人情報を別に保管/UsersController.java) | 個人情報を別の保存先へ書き、ユーザ登録コマンドに参照 ID を渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UsersController.java) |
| 2 | [RegistrationRequest.java](個人情報を別に保管/RegistrationRequest.java) | 登録に必要な表示名と、別に保管する個人情報を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/RegistrationRequest.java) |
| 3 | [PersonalInformation.java](個人情報を別に保管/PersonalInformation.java) | 別に保存されるメール・電話番号・住所を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/PersonalInformation.java) |
| 4 | [PersonalInformationStore.java](個人情報を別に保管/PersonalInformationStore.java) | 参照 ID で個人情報を保存・取得・更新・削除します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/PersonalInformationStore.java) |
| 5 | [EncryptionService.java](個人情報を別に保管/EncryptionService.java) | 別保管するデータを暗号化し、読み出す際に復号します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/EncryptionService.java) |
| 6 | [EncryptedPersonalInformation.java](個人情報を別に保管/EncryptedPersonalInformation.java) | 別保管先へ書き込む暗号文を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/EncryptedPersonalInformation.java) |
| 7 | [RegisterUserCommand.java](個人情報を別に保管/RegisterUserCommand.java) | 集約に ID・参照 ID・表示名を渡して登録を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/RegisterUserCommand.java) |
| 8 | [UserAggregate.java](個人情報を別に保管/UserAggregate.java) | 参照 ID と表示名を登録イベントに記録し、削除の指示を削除イベントにします。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserAggregate.java) |
| 9 | [UserRegisteredEvent.java](個人情報を別に保管/UserRegisteredEvent.java) | 集約の作成と投影に使う ID・参照 ID・表示名を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserRegisteredEvent.java) |
| 10 | [UserProjection.java](個人情報を別に保管/UserProjection.java) | 登録イベントを購読し、表示名と個人情報の参照 ID を持つ行を保存します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserProjection.java) |
| 11 | [UserProjectionEntity.java](個人情報を別に保管/UserProjectionEntity.java) | 後から個人情報を照会・更新するときに使う参照 ID を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserProjectionEntity.java) |
| 12 | [UserProjectionRepository.java](個人情報を別に保管/UserProjectionRepository.java) | 登録の読み取り行を保存・取得します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserProjectionRepository.java) |
| 13 | [UserApplicationService.java](個人情報を別に保管/UserApplicationService.java) | 読み取り行の参照 ID から個人情報を取得して詳細を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserApplicationService.java) |
| 14 | [UserDetailDTO.java](個人情報を別に保管/UserDetailDTO.java) | 表示用のユーザ情報と、取得できた個人情報の項目を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserDetailDTO.java) |
| 15 | [UserPersonalInfoController.java](個人情報を別に保管/UserPersonalInfoController.java) | 参照 ID で別保管した個人情報を見つけ、指定された項目を訂正します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserPersonalInfoController.java) |
| 16 | [PersonalInfoUpdateRequest.java](個人情報を別に保管/PersonalInfoUpdateRequest.java) | 個人情報のうち訂正する項目を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/PersonalInfoUpdateRequest.java) |
| 17 | [UserDeletionController.java](個人情報を別に保管/UserDeletionController.java) | 別保管の個人情報を消去し、ユーザの削除コマンドを送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserDeletionController.java) |
| 18 | [DeleteUserCommand.java](個人情報を別に保管/DeleteUserCommand.java) | ユーザ ID を指定し、削除イベントの発行を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/DeleteUserCommand.java) |
| 19 | [UserDeletedEvent.java](個人情報を別に保管/UserDeletedEvent.java) | どのユーザを削除したかを履歴に記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserDeletedEvent.java) |
| 20 | [UserDataExportController.java](個人情報を別に保管/UserDataExportController.java) | イベント履歴と参照 ID で取得できる個人情報を読み出します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserDataExportController.java) |
| 21 | [UserDataExport.java](個人情報を別に保管/UserDataExport.java) | エクスポートで返すユーザ情報と履歴をまとめます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserDataExport.java) |
| 22 | [EventExportDTO.java](個人情報を別に保管/EventExportDTO.java) | エクスポート用に各イベントを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/EventExportDTO.java) |
| 23 | [UserNotFoundException.java](個人情報を別に保管/UserNotFoundException.java) | 必要なユーザの読み取り行が存在しない場合を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/UserNotFoundException.java) |
| 24 | [PersonalInfoNotFoundException.java](個人情報を別に保管/PersonalInfoNotFoundException.java) | 訂正対象の個人情報が参照先に存在しない場合を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_33/PersonalInfoNotFoundException.java) |

- 登録・訂正・消去を行い、履歴に登録の事実が残ることを確かめます。 [個人情報のライフサイクルのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_33/PersonalInfoLifecycleIntegrationTest.java)
- 個人情報の保存先とイベントのテーブル定義を参照できます。 [別保管先の SQL](../src/main/resources/schema.sql)

## 個人情報の暗号化と鍵の消去

独立した書き込み側の部分例です。登録イベントの反映は ID と鍵の参照を保持します。テストが鍵の作成・削除、コマンド送信、復号確認を担い、業務側の送り手、集約外の購読先、照会の実装はありません。鍵の保存先はメモリです。下の別実装は暗号化をシリアライザーで行う構成で、ここで追う集約内の暗号化と鍵の消去から独立しています。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [UserAggregateAdapter.java](個人情報の暗号化と鍵の消去/UserAggregateAdapter.java) | 登録コマンドをユーザの判断につなぎ、暗号化済みのイベントの発行と履歴の反映を担います。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_35/UserAggregateAdapter.java) |
| 2 | [RegisterUserCommand.java](個人情報の暗号化と鍵の消去/RegisterUserCommand.java) | ユーザ ID、鍵の参照、登録時の個人情報を集約に渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_35/RegisterUserCommand.java) |
| 3 | [PersonalData.java](個人情報の暗号化と鍵の消去/PersonalData.java) | 履歴へ保存する前に暗号化する氏名・メールを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_35/PersonalData.java) |
| 4 | [User.java](個人情報の暗号化と鍵の消去/User.java) | 個人情報を暗号化して登録イベントを作り、反映時は ID と鍵の参照を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_35/User.java) |
| 5 | [KeyVault.java](個人情報の暗号化と鍵の消去/KeyVault.java) | 鍵参照ごとの鍵をメモリに保持し、暗号化・復号・鍵の消去を提供します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_35/KeyVault.java) |
| 6 | [EncryptionResult.java](個人情報の暗号化と鍵の消去/EncryptionResult.java) | 登録イベントに渡す暗号文を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_35/EncryptionResult.java) |
| 7 | [UserRegisteredEvent.java](個人情報の暗号化と鍵の消去/UserRegisteredEvent.java) | ID・鍵の参照・暗号文を履歴に残します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter03/_35/UserRegisteredEvent.java) |

- 鍵を作成して登録コマンドを送り、鍵の消去後に復号が失敗することを確かめます。 [鍵の消去のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter03/_35/CryptographicEraseTest.java)
- シリアライズの境界で個人情報を暗号化する例は、統合テストから参照できます。 [シリアライザーによる別実装](../src/test/java/org/example/cqrsesbooksamples/chapter03/_35/serializer/SerializerCryptoIntegrationTest.java)

## 原典の番号と掲載範囲

各番号の原典は[章のサンプル索引](../README.md)からも開けます。

| 番号 | 掲載 | 扱い |
| --- | --- | --- |
| `_01` | 掲載 | 集約のスナップショット。講義で扱う件数ベースの例です。 |
| `_03` | 原典参照 | イベント種別を条件にする別のスナップショット例です。 |
| `_04` | 掲載 | 新旧投影の並行稼働。 |
| `_06` | 原典参照 | 再生のバッチなどの設定例です。 |
| `_07`、`_08`、`_09` | 原典参照 | 注文の投影と、処理グループを分けるかまとめるかの比較例です。 |
| `_10` | 原典参照 | 商品追加を繰り返し処理する例です。注文の二重加算を防ぐ処理は掲載例で読めます。 |
| `_11` | 原典参照 | 保守中にコマンド受付を制御する例です。 |
| `_12`、`_13`、`_14`、`_15` | 原典参照 | プロセッサの登録、分割、再開、優先度を個別に扱う例です。 |
| `_16` | 掲載 | 現用と保管に分けたイベントストア。 |
| `_17`、`_20` | 原典参照 | PostgreSQL のバイト列保存と移行のデータベース別の例です。 |
| `_21` | 一部掲載 | JSON の一段・二段変換と変換前後の型を掲載します。制約の緩いスキーマで読み出す例は原典で参照できます。 |
| `_26`、`_32` | 原典参照 | 変換対象のリビジョン判定と版付きのシリアライズを個別に確かめる例です。 |
| `_30` | 掲載 | JSON を維持してリビジョンだけを進める別のチェーンです。 |
| `_33` | 掲載 | 個人情報を別に保管。 |
| `_35` | 一部掲載 | 個人情報の暗号化と鍵の消去。シリアライザーで暗号化する別方式は原典で参照できます。 |
| `_37`、`_38` | 原典参照 | 購読方式と処理グループを設定する比較例です。 |
| `_41` | 掲載 | 投影を指定位置から再生。 |
| `_42` | 原典参照 | 処理グループ名の変更を扱う部分例です。 |
| `_45` | 掲載 | セグメントの分割・統合・解放。 |
| `_43`、`_44`、`_47`、`_48`、`_50`、`_51`、`_55` | 原典参照 | セグメントの初期設定、所有の確認、運用構成や複数インスタンスへの管理操作を扱う別の例です。 |
| `_58`、`_59`、`_60`、`_61`、`_62` | 原典参照 | 例外の扱い、再試行、デッドレターキューの設定や操作を個別に扱う例です。 |
| `_63` | 掲載 | 投影結果と処理位置の進行。投影の保存先と観察の処理はテスト内実装です。 |
| `_64`、`_65` | 原典参照 | 二重加算が起きる例と、既存の読み取り行で重複を弾ける例です。 |
| `_66` | 掲載 | 重複配信で二重加算しない注文集計。 |
| `_67` | 掲載 | 注文通知のべき等性キー。 |
| `_68` | 掲載 | 失敗したイベントの再試行。テスト内実装です。 |
