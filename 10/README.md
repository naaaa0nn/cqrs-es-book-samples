# 第10章のサンプルを Go で読む

Java の全文：[第10章の完成形](完成形/README.md)

処理を並列化する前に、順序を守るキーを決める。投影をまとめて書く場合は、行と再開位置が一緒に進む形にする。

## 1. この章の核心 【公式】

- コマンドの配送先を決めるルーティングキーと、イベントを順に扱う単位は、別の目的を持つ。
- 同じ集約内で作成から更新への順序が必要でも、異なる集約間のイベントに同じ順序保証を期待できない。
- セグメントを分割すると、同じ順序制御単位を一か所に保ったまま、別の単位を並列に扱える。
- 同じ投影行への増減をバッチ内で集約すると、書き込み回数を減らせる。失敗時には投影とトークンを一緒に巻き戻す。

[同じ集約と別の集約のイベント順序の全文](完成形/同じ集約と別の集約のイベント順序/)で、注文内の順序と注文・決済間の順序を読み比べられます。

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

## 4. 公式コードを読む 【公式】

### コマンドの配送キーとイベントの順序は別々に決める

[TenantAwareRoutingStrategy.java の 12–20 行](src/main/java/org/example/cqrsesbooksamples/chapter10/_08/TenantAwareRoutingStrategy.java#L12-L20)

全文：[TenantAwareRoutingStrategy.java](完成形/テナント別のコマンド配送/TenantAwareRoutingStrategy.java)

```java
private final RoutingStrategy fallback = AnnotationRoutingStrategy.defaultStrategy();

@Override
public String getRoutingKey(CommandMessage<?> command) {
    if (command.getPayload() instanceof HasTenantId hasTenantId) {
        return hasTenantId.getTenantId();
    }
    return fallback.getRoutingKey(command);
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 12、19 | テナント情報を持たないコマンドのキーは、注釈を読む既定の戦略に委ねる。 |
| 15–18 | コマンドがテナントIDを持つときはそれを返す。同じテナント内の異なる集約に、同じ配送キーを割り当てられる。 |

【独自例】[`CommandTarget.RoutingKey`](go/routing.go) は明示フィールドからテナントIDまたは文書IDを選ぶ。イベントの処理順は別の契約で、同じ文書の作成と更新は連番で照合する。公式の `_03` が検査するのは同じ注文の作成→更新であり、`_01` では異なる集約の順序制御キーが異なることを検査する。 [`OrderEventOrderingTest`](src/test/java/org/example/cqrsesbooksamples/chapter10/_03/OrderEventOrderingTest.java) [`EventHandlerScalingTest`](src/test/java/org/example/cqrsesbooksamples/chapter10/_01/EventHandlerScalingTest.java)

### セグメントは同じ順序制御キーを同じ担当に割り当てる

[SegmentMaskFormulaTest.java の 16–28 行](src/test/java/org/example/cqrsesbooksamples/chapter10/_09/SegmentMaskFormulaTest.java#L16-L28)

全文：[SegmentMaskFormulaTest.java](src/test/java/org/example/cqrsesbooksamples/chapter10/_09/SegmentMaskFormulaTest.java)。完成形では分割・統合の操作を読みます。このテストは順序キーを振り分ける式を検査します。

```java
@Test
void 識別子はハッシュ値とマスクの論理積でセグメントへ振り分けられる() {
    Segment[] segments = Segment.computeSegments(0, 1, 2, 3);
    for (int i = 0; i < 1000; i++) {
        String sequenceIdentifier = "aggregate-" + i;
        for (Segment segment : segments) {
            boolean formula =
                (sequenceIdentifier.hashCode() & segment.getMask()) == segment.getSegmentId();
            assertEquals(formula, segment.matches(sequenceIdentifier),
                "segment=" + segment.getSegmentId() + " id=" + sequenceIdentifier);
        }
    }
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 16–20 | 四つのセグメントを用意し、各集約を表す識別子を順に試す。 |
| 21–25 | ハッシュ値のうちマスクが選ぶビットを残す。その値とセグメントIDが等しいときに担当する。公式テストはこの式を Axon の判定と照合する。 |

【独自例】[`Segment.Matches`、`Split`、`Merge`](go/routing.go) が判定と区画の計算を行う。異なる識別子が同じ担当に入ることはある。同じ識別子のイベントを分けずに、別の担当を並列に進められる。公式の運用入口はプロセッサへ分割・統合を依頼し、成功を待つ。 [`ProcessorSegmentController`](src/main/java/org/example/cqrsesbooksamples/chapter10/_09/ProcessorSegmentController.java#L15-L35)

### バッチの増減は文書ごとに合算してコミット前に書く

[BatchingDocumentViewProjection.java の 30–59 行](src/main/java/org/example/cqrsesbooksamples/chapter10/_11/BatchingDocumentViewProjection.java#L30-L59)

全文：[BatchingDocumentViewProjection.java](完成形/文書ごとの増減をまとめる投影/BatchingDocumentViewProjection.java)

```java
@EventHandler
public void on(HelpfulMarkedEvent event) {
    addPending(event.documentId(), 1);
}

@EventHandler
public void on(HelpfulUnmarkedEvent event) {
    addPending(event.documentId(), -1);
}

// すぐにUPDATEせず、バッチ内の増減をドキュメントIDごとに積んでおく
private void addPending(String documentId, int delta) {
    UnitOfWork<?> unitOfWork = CurrentUnitOfWork.get().root();
    Map<String, Integer> pending = unitOfWork.getOrComputeResource(PENDING_COUNTS, key -> {
        var counts = new LinkedHashMap<String, Integer>();
        // コミット直前（トークン更新と同じトランザクション内）にまとめて書き出す
        unitOfWork.onPrepareCommit(u -> flush(counts));
        return counts;
    });
    pending.merge(documentId, delta, Integer::sum);
}

private void flush(Map<String, Integer> pending) {
    pending.forEach((documentId, delta) -> {
        int updated = repository.addToHelpfulCount(documentId, delta);
        if (updated == 0) {
            throw new IllegalStateException("DocumentView not found: " + documentId);
        }
    });
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 30–38 | 「役に立った」の追加と取消を、同じ投影行への `+1` と `-1` に写す。 |
| 40–49 | バッチ全体で使う仮置きの表をルート作業単位に一度だけ作る。増減をIDごとに足し、コミット準備時に書き出す処理を登録する。 |
| 52–59 | 合計を一行ずつ加算する。対象行がなく更新件数が `0` なら失敗とし、そのバッチを確定させない。 |

【独自例】[`Projection.ApplyBatch`](go/projection.go) は文書ごとの変更行をメモリに仮置きする。全イベントを処理できた時点で行と再開位置を進め、失敗時は両方を前の値に保つ。

## 5. 実際の値で追う

【独自例】`doc-a` と `doc-b` は同じ `tenant-1` に属する。二つのコマンドのルーティングキーは `tenant-1`。イベント側は文書IDを順序の単位とするので、同じ二つの文書が別々のセグメントに入る。

| 操作と具体値 【独自例】 | 対応するメソッド 【公式】 | Go 関数 【独自例】 |
| --- | --- | --- |
| テナント付きコマンドを `tenant-1` で配送。テナントなしの `doc-a` ならキーは `doc-a` | `TenantAwareRoutingStrategy.getRoutingKey` | `CommandTarget.RoutingKey` |
| 根 `(ID=0, Mask=0)` を `(0, 1)` と `(1, 1)` に分割。FNV-1a の最下位ビットは `doc-a=1`、`doc-b=0` | `ProcessorSegmentController.splitSegment`、`Segment.matches` | `RootSegment`、`Segment.Split`、`Segment.Matches` |
| `doc-a` の連番 `1:作成` を投影。行は `0件 / 連番1`、再開位置は `1` | `BatchingDocumentViewProjection.on(DocumentCreatedEvent)` | `Projection.ApplyBatch(0, …)` |
| 次のバッチで `2:+1`、`3:+1`、`4:-1`。行への反映は一回で、`1件 / 連番4`、再開位置 `4` | `addPending`、`flush` | `Projection.ApplyBatch(1, …)` |
| 代わりに `2:+1`、`4:-1` が届くと連番の欠落で失敗し、行と位置はともに前のまま | 投影の失敗でトークンも戻ることを検査する `BatchingDocumentViewProjectionTest` | `ApplyBatch` が `ErrSequence` を返し、同じ位置からやり直せる |

バッチ内で別セグメントのイベントを読み飛ばしても、そのセグメントの再開位置は入力全体について進める。文書ごとの連番は担当した文書だけで照合する。公式テストは更新SQLに一度だけ障害を注入し、Go は連番の欠落で同じ確定境界を試す。

## 6. Axon の自動処理と Go の明示処理の対応表

| Axon 【公式】 | Go 【独自例】 |
| --- | --- |
| コマンド配送にルーティングキーを使用 | `RoutingKey` が配送に使うキーを計算するところまでを実装 |
| プロセッサが順序制御単位とセグメントを突き合わせる | `DocumentID.hash` と `Segment.Matches` で割り当て、セグメントごとの入力順を保つ |
| バッチの作業単位へ増減を蓄積し、トークンとともに確定する | `ApplyBatch` が変更行を仮置きし、入力を全て処理できた後に行と位置を更新 |

## 7. Go 実装の解説 【独自例】

[ルーティングとセグメント](go/routing.go) に二種類のキーを置く。[投影](go/projection.go) は変更予定の行を文書IDでまとめる。失敗時は仮の行を捨て、成功した場合に書き込み対象行数を返す。

## 8. 動かし方

リポジトリのルートで実行する。

```sh
go test ./10/...
```

## 9. 失敗例と試す問い 【独自例】

[テスト](go/projection_test.go) では、分割後の二つのセグメントを独立した goroutine で処理する。別のテストで連番の欠落を入れ、先に処理できた `+1` が残らず、再開位置も進まないことを確かめる。

1. `doc-a` の `2:+1` を作成より先に置くと、どこで弾かれるか。
2. 二つの文書を一つのセグメントに戻した場合、一つのバッチの書き込み行数は何に比例するか。
3. 高負荷のテナント一つをテナントIDだけでルーティングすると、配送先を増やした効果はそのテナントにも届くか。コマンド側のキーと投影側のキーそれぞれで考える。

## 10. 簡略化と限界 【独自例】

Go のハッシュは FNV-1a で、Java の `hashCode` との互換性はない。各投影は単一の処理担当が所有し、他とメモリを共有しない。分割・統合はマスクの計算だけを扱う。実運用ではトークンと投影のトランザクション、処理中の所有権移譲、再配信、書き込み競合への対処が必要になる。行数は模型のカウンタであり、公式テストでは、50件の増分が投影され、更新SQLが5回以下になることを検査している。

## 11. 抜けの点検 【公式】

- 本体の `_01`、`_03`、`_08`、`_09`、`_11`、テストの `_01`、`_03`、`_04`、`_06`、`_08`、`_09`、`_11` を地図で扱った。`_08`、`_09`、`_11` は公式コードを読む節、`_01` と `_03` はその順序保証の比較でも扱った。`_04` と `_06` はテストだけがある。既定キーの抽出とノード数変更時の再割当は地図に示した。Go はキーとセグメントの計算に絞り、ノードの選択は扱わない。
- `src/main/resources` はシリアライズ関連の設定として地図に示した。結合テストのアプリ起動クラスは設定を読み込む補助なので個別解説を省いた。この章に公式スニペット用ディレクトリはない。
