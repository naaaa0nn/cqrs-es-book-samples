# 第10章の Java 完成形

並列処理を読む例が四つあります。迷ったら第10講で扱う「処理担当の分割と統合」を読み、コマンドの配送や投影の書き出しを調べるときは対応する例へ進んでください。

| テーマ | 答える問い | 最初に読むファイル | 選んだ理由と他のテーマとの違い |
| --- | --- | --- | --- |
| [処理担当の分割と統合](処理担当の分割と統合/) | 動作中の投影でセグメントを分け、再び統合するにはどこを呼びますか。 | [ProcessorSegmentController.java](処理担当の分割と統合/ProcessorSegmentController.java) | 第10講の中心例です。起動したプロセッサで担当数が変わることを結合テストが確かめます。 |
| [テナント別のコマンド配送](テナント別のコマンド配送/) | コマンドをテナント単位で同じ配送先へ送るには、どの値を使いますか。 | [TenantAwareRoutingStrategy.java](テナント別のコマンド配送/TenantAwareRoutingStrategy.java) | 第10講で投影のセグメントと比較する、コマンド配送キーの独立例です。 |
| [文書ごとの増減をまとめる投影](文書ごとの増減をまとめる投影/) | 複数のイベントを処理するとき、いつ文書別の増減を保存しますか。 | [BatchingDocumentViewProjection.java](文書ごとの増減をまとめる投影/BatchingDocumentViewProjection.java) | 第10講で扱う投影例です。まとめ書きの設定・投影・書き込みと、失敗後の再試行を追えます。 |
| [同じ集約と別の集約のイベント順序](同じ集約と別の集約のイベント順序/) | 同じ注文の作成・更新と、注文・決済の別集約から届く事実では、どこまで順序を期待できますか。 | [OrderProjection.java](同じ集約と別の集約のイベント順序/OrderProjection.java) | セグメントを操作する前に、何を一つの順序制御単位として扱うかを二つの例で比べられます。 |

## 処理担当の分割と統合

分割・統合の操作例です。呼び出し元は結合テストで、運用 API は原典にありません。デモ用の投影には行更新がなく、そのイベントの発行元も原典にありません。テストではプロセッサの設定と、順序キーをセグメントへ割り当てる式も確認できます。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [ProcessorSegmentController.java](処理担当の分割と統合/ProcessorSegmentController.java) | プロセッサに分割・統合を依頼し、処理結果を待ちます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_09/ProcessorSegmentController.java) |
| 2 | [SampleProjection.java](処理担当の分割と統合/SampleProjection.java) | 分割・統合を試すための処理グループを持つデモ用ハンドラです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_09/SampleProjection.java) |
| 3 | [SomethingHappenedEvent.java](処理担当の分割と統合/SomethingHappenedEvent.java) | デモ用ハンドラが受け取るイベントです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_09/SomethingHappenedEvent.java) |

関連するテスト・設定の原典

- [プロセッサ設定と動作中の分割・統合の結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter10/_09/ProcessorSegmentControllerTest.java)
- [デモ用投影を取り込む起動構成](../src/test/java/org/example/cqrsesbooksamples/chapter10/_09/Chapter10_09TestApplication.java)
- [割り当て式と Axon の判定を比較するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter10/_09/SegmentMaskFormulaTest.java)
- [シリアライザ設定](../src/main/resources/application.properties)

## テナント別のコマンド配送

ルーティングの部分例です。テナント付きのコマンドではテナント ID をキーにし、その他は既定の方法へ委ねます。配送の呼び出しはテストで、アプリの送信元、コマンドハンドラ、分散バスへの組み込みは原典にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [TenantAwareRoutingStrategy.java](テナント別のコマンド配送/TenantAwareRoutingStrategy.java) | コマンドを検査し、テナント ID または既定の配送キーを返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_08/TenantAwareRoutingStrategy.java) |
| 2 | [TenantScopedCommand.java](テナント別のコマンド配送/TenantScopedCommand.java) | 注文を対象にし、その複合 ID からテナント ID を渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_08/TenantScopedCommand.java) |
| 3 | [OrderId.java](テナント別のコマンド配送/OrderId.java) | テナント ID と注文 ID を持つ複合識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_08/OrderId.java) |
| 4 | [HasTenantId.java](テナント別のコマンド配送/HasTenantId.java) | 配送キーとして使うテナント ID の受け渡しを定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_08/HasTenantId.java) |

関連するテスト・設定の原典

- [テナント ID と既定キーを検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter10/_08/TenantAwareRoutingStrategyTest.java)

## 文書ごとの増減をまとめる投影

まとめ書きの独立した投影例です。作業単位に貯めた文書別の増減をコミット準備時に書きます。イベントの発行元は結合テストで、保存した行のアプリ向け照会は原典にありません。再試行テストが検査するのは最終件数です。セグメント再配分中のトークン位置と件数の対応は扱いません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [BatchingDocumentViewProjection.java](文書ごとの増減をまとめる投影/BatchingDocumentViewProjection.java) | 文書を投影し、文書ごとの増減をまとめてコミット準備時に書き出します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_11/BatchingDocumentViewProjection.java) |
| 2 | [DocumentCreatedEvent.java](文書ごとの増減をまとめる投影/DocumentCreatedEvent.java) | 文書の照会行を作る契機です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_11/DocumentCreatedEvent.java) |
| 3 | [HelpfulMarkedEvent.java](文書ごとの増減をまとめる投影/HelpfulMarkedEvent.java) | 文書の「役に立った」件数を増やす事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_11/HelpfulMarkedEvent.java) |
| 4 | [HelpfulUnmarkedEvent.java](文書ごとの増減をまとめる投影/HelpfulUnmarkedEvent.java) | 文書の「役に立った」件数を減らす事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_11/HelpfulUnmarkedEvent.java) |
| 5 | [DocumentView.java](文書ごとの増減をまとめる投影/DocumentView.java) | 文書 ID ごとの照会用データと件数を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_11/DocumentView.java) |
| 6 | [DocumentViewRepository.java](文書ごとの増減をまとめる投影/DocumentViewRepository.java) | 文書ごとに貯めた増減をデータベースの行に反映します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_11/DocumentViewRepository.java) |
| 7 | [AxonConfig.java](文書ごとの増減をまとめる投影/AxonConfig.java) | 文書投影のプロセッサ、バッチサイズ、初期セグメント数を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_11/AxonConfig.java) |

関連するテスト・設定の原典

- [書き出し回数と、失敗後の再試行による件数を検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter10/_11/BatchingDocumentViewProjectionTest.java)
- [投影と JPA を組み合わせる起動構成](../src/test/java/org/example/cqrsesbooksamples/chapter10/_11/Chapter10_11TestApplication.java)
- [シリアライザ設定](../src/main/resources/application.properties)

## 同じ集約と別の集約のイベント順序

二つの独立した部分例です。同一注文の例では、テストが作成・更新の順に発行し、その順で購読型プロセッサから投影に届くことを検査します。別集約の例では注文作成と決済処理済みを同じハンドラが受け取れても、テストでは順序制御単位が異なります。イベントの発行元と実際の行更新は例にありません。

別集約の購読例の `OrderCreatedEvent（別集約の購読例）.java` は、原典では `OrderCreatedEvent` です。注文投影と別集約の購読ハンドラにある「削除済み」は旧紙面への注記です。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [OrderProjection.java](同じ集約と別の集約のイベント順序/OrderProjection.java) | 同じ注文の作成と更新を順に受ける投影の例です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_03/OrderProjection.java) |
| 2 | [OrderCreatedEvent.java](同じ集約と別の集約のイベント順序/OrderCreatedEvent.java) | 同じ注文の更新に先行する作成の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_03/OrderCreatedEvent.java) |
| 3 | [OrderUpdatedEvent.java](同じ集約と別の集約のイベント順序/OrderUpdatedEvent.java) | 作成済みの注文が更新された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_03/OrderUpdatedEvent.java) |
| 4 | [OrderId.java](同じ集約と別の集約のイベント順序/OrderId.java) | 作成と更新が同じ注文を指す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_03/OrderId.java) |
| 5 | [CrossAggregateEventHandler.java](同じ集約と別の集約のイベント順序/CrossAggregateEventHandler.java) | 注文集約と決済集約の事実を同じハンドラで受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_01/CrossAggregateEventHandler.java) |
| 6 | [OrderCreatedEvent（別集約の購読例）.java](同じ集約と別の集約のイベント順序/OrderCreatedEvent（別集約の購読例）.java) | 別集約と比較する例で、注文側が作成された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_01/OrderCreatedEvent.java) |
| 7 | [PaymentProcessedEvent.java](同じ集約と別の集約のイベント順序/PaymentProcessedEvent.java) | 別集約と比較する例で、決済側が処理を終えた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter10/_01/PaymentProcessedEvent.java) |

関連するテスト・設定の原典

- [同じ注文の作成と更新が発生順に届くことを検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter10/_03/OrderEventOrderingTest.java)
- [異なる集約の購読と順序制御単位を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter10/_01/EventHandlerScalingTest.java)

## 番号ごとの掲載範囲

| 番号 | 掲載範囲と理由 |
| --- | --- |
| `_01` | 一部採用。注文と決済の異なる集約を購読するハンドラとイベント型を収録します。無状態ハンドラの別例は省きます。 |
| `_03` | 採用。作成・更新を同一注文内で処理する順序を検査する例です。 |
| `_04` | 未掲載。既定のコマンド配送キーを検査するテストです。 |
| `_06` | 未掲載。剰余で振り分ける比較用のテストです。 |
| `_08` | 採用。テナント ID を使う配送キーを示します。 |
| `_09` | 採用。分割・統合の操作例です。割り当て式と起動設定はテストの原典から読めます。 |
| `_11` | 採用。文書 ID ごとの増減をまとめて投影します。 |

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` の側です。
