# 第10章のサンプルを Go で読む

処理を並列化する前に、順序を守るキーを決める。投影をまとめて書く場合は、行と再開位置が一緒に進む形にする。

## 1. この章の核心 【公式】

- コマンドの配送先を決めるルーティングキーと、イベントを順に扱う単位は、別の目的を持つ。
- 同じ集約内で作成から更新への順序が必要でも、異なる集約間のイベントに同じ順序保証を期待できない。
- セグメントを分割すると、同じ順序制御単位を一か所に保ったまま、別の単位を並列に扱える。
- 同じ投影行への増減をバッチ内で集約すると、書き込み回数を減らせる。失敗時には投影とトークンを一緒に巻き戻す。

## 2. 公式サンプルの地図 【公式】

| 単位 | 主な実装 | 主なテスト |
| --- | --- | --- |
| `_01` | [HighLoadEventHandler.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_01/HighLoadEventHandler.java) の `on` と [CrossAggregateEventHandler.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_01/CrossAggregateEventHandler.java) の `handle` のコメントが状態を持たない処理と集約横断の順序を説明する。 | [EventHandlerScalingTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_01/EventHandlerScalingTest.java) が複数の集約のイベントを受け取り、既定の順序制御キーが異なることを検査する。 |
| `_03` | [OrderProjection.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_03/OrderProjection.java) の二つの `on` が同じ注文の作成・更新を受ける。 | [OrderEventOrderingTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_03/OrderEventOrderingTest.java) が購読型プロセッサに登録したスパイで同一集約の順序を検査する。 |
| `_04` | 本体はテスト内のルーティング例にある。 | [DefaultRoutingStrategyTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_04/DefaultRoutingStrategyTest.java) が集約IDの抽出と同じキーの配送先を検査する。 |
| `_06` | 本体はテスト内の剰余による分割例にある。 | [ModuloShardingTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_06/ModuloShardingTest.java) がノード数を変えた場合に割当が変わることを検査する。 |
| `_08` | [TenantAwareRoutingStrategy.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_08/TenantAwareRoutingStrategy.java#L15-L21) の `getRoutingKey` がテナントIDを選び、テナント付きでなければ既定戦略に委ねる。 | [TenantAwareRoutingStrategyTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_08/TenantAwareRoutingStrategyTest.java) がテナント有無と同一テナント内のキーを検査する。 |
| `_09` | [ProcessorSegmentController.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_09/ProcessorSegmentController.java#L15-L35) の `splitSegment` / `mergeSegment` が指定プロセッサで分割・統合を待ち、失敗をエラーにする。[SampleProjection.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_09/SampleProjection.java) が対象グループのハンドラを持つ。 | [SegmentMaskFormulaTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_09/SegmentMaskFormulaTest.java) がマスク式と一意割当を、[ProcessorSegmentControllerTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_09/ProcessorSegmentControllerTest.java) が運用操作を検査する。 |
| `_11` | [AxonConfig.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_11/AxonConfig.java) の `configure` がバッチサイズ `100`・初期セグメント数 `1` を指定する。[BatchingDocumentViewProjection.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_11/BatchingDocumentViewProjection.java#L41-L58) の `addPending` と `flush` が文書単位で増減をまとめ、[DocumentViewRepository.java](src/main/java/org/example/cqrsesbooksamples/chapter10/_11/DocumentViewRepository.java) の `addToHelpfulCount` で書く。 | [BatchingDocumentViewProjectionTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_11/BatchingDocumentViewProjectionTest.java) が更新の集約と失敗後の再試行を、[UpdateCountingStatementInspector.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_11/UpdateCountingStatementInspector.java) が更新SQL数の観測を担う。 |
| リソース | [application.properties](src/main/resources/application.properties) がアプリ名とシリアライザを指定する。 | 各結合テストに起動設定が付く。 |

## 3. Java を読むための最小限 【公式】

[共通ビルド設定](../build.gradle.kts) の Axon Framework は `4.13.1`。

| 注釈・API | Axon の処理 |
| --- | --- |
| `RoutingStrategy.getRoutingKey` | 分散コマンドの配送に使うキーを返す。既定戦略は `@TargetAggregateIdentifier` などの注釈から取り出す。 |
| `@ProcessingGroup` / `@EventHandler` | ハンドラを処理グループに配置し、プロセッサがイベントを届ける。 |
| `StreamingEventProcessor.splitSegment` / `mergeSegment` | プロセッサのセグメント構成を変更する。公式コントローラは `join()` で結果を待って成功を確認する。 |
| `CurrentUnitOfWork.get().root()` / `onPrepareCommit` | バッチのルート作業単位に一時データを置く。コミット準備時に一度呼ばれる処理を登録し、投影を書き出す。 |

## 4. 実際の値で追う

【独自例】`doc-a` と `doc-b` は同じ `tenant-1` に属する。二つのコマンドのルーティングキーは `tenant-1`。イベント側は文書IDを順序の単位とするので、同じ二つの文書が別々のセグメントに入る。

| 操作と具体値 【独自例】 | 対応するメソッド 【公式】 | Go 関数 【独自例】 |
| --- | --- | --- |
| テナント付きコマンドを `tenant-1` で配送。テナントなしの `doc-a` ならキーは `doc-a` | `TenantAwareRoutingStrategy.getRoutingKey` | `CommandTarget.RoutingKey` |
| 根 `(ID=0, Mask=0)` を `(0, 1)` と `(1, 1)` に分割。FNV-1a の最下位ビットは `doc-a=1`、`doc-b=0` | `ProcessorSegmentController.splitSegment`、`Segment.matches` | `RootSegment`、`Segment.Split`、`Segment.Matches` |
| `doc-a` の連番 `1:作成` を投影。行は `0件 / 連番1`、再開位置は `1` | `BatchingDocumentViewProjection.on(DocumentCreatedEvent)` | `Projection.ApplyBatch(0, …)` |
| 次のバッチで `2:+1`、`3:+1`、`4:-1`。行への反映は一回で、`1件 / 連番4`、再開位置 `4` | `addPending`、`flush` | `Projection.ApplyBatch(1, …)` |
| 代わりに `2:+1`、`4:-1` が届くと連番の欠落で失敗し、行と位置はともに前のまま | 投影の失敗でトークンも戻ることを検査する `BatchingDocumentViewProjectionTest` | `ApplyBatch` が `ErrSequence` を返し、同じ位置からやり直せる |

バッチ内で別セグメントのイベントを読み飛ばしても、そのセグメントの再開位置は入力全体について進める。文書ごとの連番は担当した文書だけで照合する。公式テストは更新SQLに一度だけ障害を注入し、Go は連番の欠落で同じ確定境界を試す。

## 5. Axon の自動処理と Go の明示処理の対応表

| Axon 【公式】 | Go 【独自例】 |
| --- | --- |
| コマンド配送にルーティングキーを使用 | `RoutingKey` が配送に使うキーを計算するところまでを実装 |
| プロセッサが順序制御単位とセグメントを突き合わせる | `DocumentID.hash` と `Segment.Matches` で割り当て、セグメントごとの入力順を保つ |
| バッチの作業単位へ増減を蓄積し、トークンとともに確定する | `ApplyBatch` が変更行を仮置きし、入力を全て処理できた後に行と位置を更新 |

## 6. Go 実装の解説 【独自例】

[ルーティングとセグメント](go/routing.go) に二種類のキーを置く。[投影](go/projection.go) は変更予定の行を文書IDでまとめる。失敗時は仮の行を捨て、成功した場合に書き込み対象行数を返す。

## 7. 動かし方

リポジトリのルートで実行する。

```sh
go test ./10/...
```

## 8. 失敗例と試す問い 【独自例】

[テスト](go/projection_test.go) では、分割後の二つのセグメントを独立した goroutine で処理する。別のテストで連番の欠落を入れ、先に処理できた `+1` が残らず、再開位置も進まないことを確かめる。

1. `doc-a` の `2:+1` を作成より先に置くと、どこで弾かれるか。
2. 二つの文書を一つのセグメントに戻した場合、一つのバッチの書き込み行数は何に比例するか。
3. 高負荷のテナント一つをテナントIDだけでルーティングすると、配送先を増やした効果はそのテナントにも届くか。コマンド側のキーと投影側のキーそれぞれで考える。

## 9. 簡略化と限界 【独自例】

Go のハッシュは FNV-1a で、Java の `hashCode` との互換性はない。各投影は単一の処理担当が所有し、他とメモリを共有しない。分割・統合はマスクの計算だけを扱う。実運用ではトークンと投影のトランザクション、処理中の所有権移譲、再配信、書き込み競合への対処が必要になる。行数は模型のカウンタであり、公式テストでは、50件の増分が投影され、更新SQLが5回以下になることを検査している。

## 10. 抜けの点検 【公式】

- 本体の `_01`、`_03`、`_08`、`_09`、`_11`、テストの `_01`、`_03`、`_04`、`_06`、`_08`、`_09`、`_11` を地図で扱った。`_04` と `_06` はテストだけがある。
- `src/main/resources` はシリアライズ関連の設定として地図に示した。結合テストのアプリ起動クラスは設定を読み込む補助なので個別解説を省いた。この章に公式スニペット用ディレクトリはない。
