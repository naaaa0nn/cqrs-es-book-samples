# 第1章 イベントの表現と Outbox（サンプルからの推定）

Java の全文：[第1章の完成形](完成形/README.md)

## 1. この章の核心

- 【公式】イベントは過去の事実を表すデータで、型、発生時刻、その事実に固有の値を持つ。
- 【公式】業務データと配送待ちメッセージを同じトランザクションで確定させると、片方だけ保存される失敗を防げる。
- 【独自例】Outbox に書いた時点で保証するのは配送待ちの記録まで。今回の復元元は注文の現在行であり、Outbox メッセージには配送に必要な情報を入れる。

## 2. 公式サンプルの地図

| 【公式】テストの単位 | 読む場所 | 確かめること |
| --- | --- | --- |
| `src/test` の `_01` | [`EventDataRepresentationTest.EventData` と JSON の比較](src/test/java/org/example/cqrsesbooksamples/chapter01/_01/EventDataRepresentationTest.java) | 入荷・出荷の型と時刻は共通の項目。倉庫や出荷先は事実に応じたデータ。 |
| `src/test` の `_02` | [`OutboxPatternTest` の保存とロールバック](src/test/java/org/example/cqrsesbooksamples/chapter01/_02/OutboxPatternTest.java#L23-L45) | H2 で注文と送信用メッセージを確定し、続く失敗では片方も増えないことを確かめる。 |

## 3. Java を読むための最小限

【公式】`record EventData` の括弧内に、JSON として確かめる値が並ぶ。Jackson の `writeValueAsString` で JSON にし、`readTree` で JSON の構造を比較する。Outbox のテストは JDBC の `setAutoCommit(false)` で書き込みの単位を明示し、同じ接続で `commit` または `rollback` する。

## 4. 公式コードを読む

### 入荷と出荷を同じ形のイベントとして渡す

【公式】[EventDataRepresentationTest.java](src/test/java/org/example/cqrsesbooksamples/chapter01/_01/EventDataRepresentationTest.java#L28-L43)

全文：[EventDataRepresentationTest.java](完成形/イベントの表現/EventDataRepresentationTest.java)

~~~java
        var stocked = new EventData(
            "ProductStocked",
            Instant.parse("2024-12-15T09:30:00Z"),
            Map.of(
                "stockId", "STK-001",
                "warehouseId", "WH-TOKYO",
                "items", List.of(Map.of(
                    "productId", "ABC123", "quantity", 5, "batchNumber", "LOT-2024-45"))));
        var shipped = new EventData(
            "ProductShipped",
            Instant.parse("2024-12-20T14:15:00Z"),
            Map.of(
                "shipmentId", "SHP-002",
                "destinationId", "STORE-05",
                "items", List.of(Map.of(
                    "productId", "ABC123", "quantity", 3, "trackingCode", "TRK-789456"))));
~~~

| 行 | イベントとしての意味 |
| --- | --- |
| 28–30、36–38 | 型で入荷と出荷を区別し、どちらも発生時刻を UTC で渡す。 |
| 31–35 | 入荷した事実に倉庫とロットを添える。商品 `ABC123` の入荷数は5。 |
| 39–43 | 出荷した事実に出荷先と追跡番号を添える。同じ商品の出荷数は3。 |

共通の3項目は [`record EventData`](src/test/java/org/example/cqrsesbooksamples/chapter01/_01/EventDataRepresentationTest.java#L19-L23) の宣言で分かる。[JSON の検査](src/test/java/org/example/cqrsesbooksamples/chapter01/_01/EventDataRepresentationTest.java#L95-L99) は文字列を構文木として比較する。

【独自例】[`OrderPlaced` と `Store.Place`](go/outbox.go) が、注文の事実を同じ3項目で表し、JSON にする。[`TestPlaceStoresOrderAndMessage`](go/outbox_test.go) は保存した JSON を読み戻す。

### 注文と配送待ちの行を一緒に確定する

【公式】[OutboxPatternTest.java](src/test/java/org/example/cqrsesbooksamples/chapter01/_02/OutboxPatternTest.java#L26-L45)

全文：[OutboxPatternTest.java](完成形/注文とOutboxの同時確定/OutboxPatternTest.java)

~~~java
            // BEGIN TRANSACTION 〜 COMMIT: 注文とOutboxメッセージを同時に保存する
            conn.setAutoCommit(false);
            try (var stmt = conn.createStatement()) {
                stmt.execute("INSERT INTO orders (id, customer_id) VALUES ('order-1', 'customer-1')");
                stmt.execute("INSERT INTO outbox (message_id, message_type, payload) "
                    + "VALUES ('msg-1', 'OrderPlaced', '{\"orderId\":\"order-1\"}')");
            }
            conn.commit();

            assertThat(count(conn, "orders")).isEqualTo(1);
            assertThat(count(conn, "outbox")).isEqualTo(1);

            // 途中で失敗したらロールバックされ、注文だけ・メッセージだけの状態は残らない
            try (var stmt = conn.createStatement()) {
                stmt.execute("INSERT INTO orders (id, customer_id) VALUES ('order-2', 'customer-2')");
            }
            conn.rollback();

            assertThat(count(conn, "orders")).isEqualTo(1);
            assertThat(count(conn, "outbox")).isEqualTo(1);
~~~

| 行 | Outbox としての意味 |
| --- | --- |
| 26–33 | 自動コミットを切り、同じ接続で `order-1` とそのメッセージ `msg-1` を書いて、まとめて確定する。 |
| 35–36 | 確定後は注文とメッセージが1件ずつある。 |
| 38–45 | `order-2` を書いたところで失敗した場合を明示的なロールバックで再現し、件数が両方とも1のままか確かめる。 |

【独自例】[`Store.Place`](go/outbox.go) は、JSON 化と重複検査を済ませてから、ロック内で両方のマップを書き換える。[`TestPlaceStoresOrderAndMessage`](go/outbox_test.go) はメッセージ ID の重複で失敗させ、2件目が残らないことを確かめる。

## 5. 実際の値で追う

| 手順 | 【公式】Java で追う箇所 | 【独自例】Go の値と関数 |
| --- | --- | --- |
| 事実を表す | `EventData` は型と日時とデータを持つ | `Store.Place` が `OrderPlaced`、`2026-01-02T09:00:00Z`、`orderId = "o-1"` を JSON にする。 |
| 注文と配送待ちの記録を確定 | `OutboxPatternTest` の2つの `INSERT` と `commit()` | `Store.Place` が同じロックの中で `orders["o-1"]` と `outbox["m-1"]` を更新する。 |
| 失敗 | 同じテストが2件目の注文を `rollback()` | `Place` に `o-2` と既存の `m-1` を渡すと `ErrDuplicate`。 `o-2` は存在せず、`m-1` は `o-1` の事実を示す。 |

## 6. Axon の自動処理と Go の明示処理の対応表

この章の公式テストは Jackson と JDBC を直接使うため、Axon が自動で担う処理はない。

| 【公式】Java の明示処理 | 【独自例】Go の明示処理 |
| --- | --- |
| Jackson が `record` を JSON にする | `json.Marshal` が型、時刻、データを JSON にする |
| JDBC のトランザクションで2件を確定する | 重複チェック後、同じロックで2つのマップを更新する |

## 7. Go 実装の解説

【独自例】[`Store.Place`](go/outbox.go) は、JSON 変換と重複チェックを終えてから注文・Outbox をともに更新する。Outbox の内容が参照経由で変わらないよう、保存した JSON は文字列で返す。[`TestPlaceStoresOrderAndMessage`](go/outbox_test.go) は、保存、JSON の読み戻し、両方向の重複を検査する。

## 8. 動かし方

リポジトリのルートで実行する。

~~~bash
go test ./01/...
~~~

## 9. 失敗例と試す問い

【独自例】既存メッセージ ID に別の注文を結び付けようとしたとき、片方だけ保存されないことを `TestPlaceStoresOrderAndMessage` が確かめる。

1. 重複するメッセージ ID の検査より前に注文を書いたら、どのアサーションが落ちるか。
2. `timestamp` を外した JSON を読み戻したとき、受け手は発生時刻と受信時刻をどう区別できるか。
3. 配送直後にプロセスが止まり、同じ `m-1` が再配送されたとき、受け手は何を重複判定のキーにできるか。

## 10. 簡略化と限界

【独自例】メモリ上の2つのマップで単一トランザクションを模す。実運用では両方を同じ永続 DB トランザクションで確定し、配送ワーカーと受け手の重複排除を設計する。プロセスが停止すればこの模型の記録は失われる。

## 11. 抜けの点検

公式のテスト単位は `src/test` の `_01` と `_02` の2つ。いずれも第2節の地図、第4節の抜粋、第5節の具体値で扱った。公式の `src/main` と `snippets` はこの章にはない。
