# 第1章 Java の完成形

二つの独立した例を掲載しています。保存の境界を知りたい場合は、注文と Outbox の同時確定から読んでください。

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` 側です。

| テーマ | 答える問い | 最初に読むファイル | この例で追える範囲 |
| --- | --- | --- | --- |
| [注文とOutboxの同時確定](注文とOutboxの同時確定/) | 注文だけが確定して配送待ちの記録が欠ける事態をどう防ぎますか。 | [OutboxPatternTest.java](注文とOutboxの同時確定/OutboxPatternTest.java) | 注文と配送待ちの同時コミットと、注文だけを挿入した後のロールバックを一つのテストで追えます。 |
| [イベントの表現](イベントの表現/) | 入荷と出荷で共通の項目と、事実ごとに変わる項目をどう表しますか。 | [EventDataRepresentationTest.java](イベントの表現/EventDataRepresentationTest.java) | イベントの値から JSON を組み立てて比較する例です。配送待ちの行の保存は別の例で扱います。 |

## 注文とOutboxの同時確定

独立した例です。実装とテーブル定義はテスト内にあります。Outbox 行を配信する送り手と、メッセージを受け取る購読先の実装はありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [OutboxPatternTest.java](注文とOutboxの同時確定/OutboxPatternTest.java) | 同じ H2 接続で注文行と配送待ちの行を確定し、途中失敗後にどちらの行数も増えないことを確かめます。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter01/_02/OutboxPatternTest.java) |

## イベントの表現

独立した例です。イベントの型と JSON 変換はテスト内で使われます。イベントの発行元と購読先の実装はありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [EventDataRepresentationTest.java](イベントの表現/EventDataRepresentationTest.java) | 入荷と出荷を型・発生時刻・データで表し、JSON にした内容を比較します。 | [原典](../src/test/java/org/example/cqrsesbooksamples/chapter01/_01/EventDataRepresentationTest.java) |

## 原典の番号と掲載範囲

各番号の原典は[章のサンプル索引](../README.md)からも開けます。

| 番号 | 掲載 | 扱い |
| --- | --- | --- |
| `_01` | 掲載 | イベントの表現。テスト内の JSON 変換です。 |
| `_02` | 掲載 | 注文と Outbox の同時確定。テスト内の JDBC 実装です。 |
