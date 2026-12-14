# 第2講 付録　イベントの正本に RDB を使わないと、何が変わりますか

**正本の保存先を変えると、期待版を照合する方法と、残りの履歴を読む方法が変わります。** 「どの状態で判断したか」を追記時に照合し、「どこまで画面に反映したか」を読み取りモデルと一緒に残す必要は、どの構成にもあります。

**【独自例】** [本編](講義2.md)と同じ予約 `r-1`、枠 `room-a` を使います。[イベント表](講義2.md#event-rows)の全体位置 980 まで反映した画面は残席 3、981 で `r-1` の席を一つ確保して残席 2 です。982〜1000 は残席を変えないイベントです。比較表は設計例です。製品の挙動は公開の公式文書で確認した範囲を示し、リポジトリの Axon サンプルは[本編の表](講義2.md#sample-layout)で扱います。

<a id="comparison"></a>

## 保存先を選ぶと、どの設計判断が変わりますか

| 問い | RDB のイベント表 | KurrentDB（旧 EventStoreDB） | DynamoDB のイベント項目 |
| --- | --- | --- | --- |
| 全体位置を何が与えますか。 | 採番列はアプリケーションと DB で設計します。採番順と確定順の差は[本編の四つの方法](講義2.md#read-order)で扱います。変更ログを読む場合は、ログ上の処理位置を持ちます。 | `$all` の全体ログに `commit` と `prepare` の座標があります。購読の処理位置に使えます。[読み取り位置](https://docs.kurrent.io/clients/golang/v1.1/reading-events) | 全体位置の代わりに、DynamoDB Streams から通知されるシャードごとのシーケンス番号を処理位置として持ちます。イベントを別項目にすると、同じパーティションキーでも個々の項目をまたぐ順序は保証されません。[Streams の順序](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Streams.html) |
| 正本、読み取りモデル、処理位置を同時に確定できますか。 | 三つを同じ DB トランザクションに入れる同期設計なら可能です。非同期投影では正本の追記と投影の確定を分けます。[配置と境界](講義2.md#query) | 外部 DB の読み取りモデルと処理位置を、KurrentDB の原子追記に含めることはできません。外部 DB の中で二つを確定します。[原子追記の対象](https://docs.kurrent.io/clients/node/v1.3/appending-events) | すべてが同一アカウント・同一リージョン内の DynamoDB 項目で、処理位置もアプリケーションが持つ項目なら、同じ `TransactWriteItems` に含められます。Streams の通知や外部 ACK はこのトランザクションに含まりません。[トランザクションの範囲](https://docs.aws.amazon.com/amazondynamodb/latest/APIReference/API_TransactWriteItems.html) |
| 全件の再構築をどこから始めますか。 | 保持しているイベント表から読みます。変更ログでライブ処理へ接続するなら、初期読み取りとログの切替位置をそろえます。[PostgreSQL のログと初期スナップショット](https://www.postgresql.org/docs/18/logicaldecoding-explanation.html) | 保持している全体ログ `$all`、または対象の各ストリームを先頭から読みます。[読み取りの入口](https://docs.kurrent.io/clients/golang/v1.1/reading-events) | 通知の保持期間に依存できないため、正本のイベント表から対象ストリームを列挙し、ストリームごとに集約内連番（版）の順で読みます。[Query のキーと順序](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Query.KeyConditionExpressions.html) |
| 後から読める履歴はいつまで残りますか。 | 表のイベントは削除・アーカイブ方針に従います。変更ログを使う場合は製品や設定で保持が決まり、例えば PostgreSQL のレプリケーションスロットは必要なログを保持します。[PostgreSQL のログ保持](https://www.postgresql.org/docs/18/logicaldecoding-explanation.html) | ストリームの保持設定と削除に従います。`$all` には期限切れのイベントが見える場合もありますが、物理削除後はバックアップが必要です。[保持設定](https://docs.kurrent.io/server/v26.0/features/streams)・[物理削除の影響](https://docs.kurrent.io/server/v26.2/operations/scavenge) | DynamoDB Streams の通知は 24 時間です。長期の再生に必要なイベントは、別途、正本の項目として保持します。[Streams の保持期間](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Streams.html) |

<a id="append"></a>

## 同じ予約の二重取消と、最後の一席をどう防ぎますか

二つの取消は、保存済みの事実が 3 件ある `r-1` に、次の集約内連番 3 で追記しようとします。どの構成でも、同じ集約の同じ次番号を片方だけが取れるようにします。最後の一席では、二つの依頼を別々の予約のまま照合しても競合しません。両方とも枠 `room-a` のストリームで照合し、負けた側は残席 0 を読み直します。[本編の二重取消と枠の競合](講義2.md#acid)

### KurrentDB では、期待版 3 をどう渡しますか

Go クライアントの `AppendToStream` では、読み取った末尾の `StreamRevision` を `StreamState` に指定します。第1講・本編の期待版 3 は次に付ける連番なので、KurrentDB に照合させる末尾の番号は **2** です。空のストリームなら `NoStream` を指定します。先に連番 3 が確定すると、二件目が渡した末尾 2 の条件は通りません。[名称変更](https://docs.kurrent.io/server/v25.0/quick-start/upgrade-guide)、[Go クライアントの追記と競合検出](https://docs.kurrent.io/clients/golang/v1.1/appending-events)

複数ストリームを原子的に確定する場合、KurrentDB **25.1 以降**は `multiStreamAppend` を使え、Go クライアント v1.1 の公式例には `MultiStreamAppend` があります。**26.1 以降**の `appendRecords` は Node クライアント v1.3 の公式資料で確認でき、Go クライアントでの対応は未確認です。[Go の複数ストリーム追記](https://docs.kurrent.io/clients/golang/v1.1/appending-events#append-to-multiple-streams)、[API と KurrentDB の対応版](https://docs.kurrent.io/clients/node/v1.3/appending-events#atomic-appends)

### DynamoDB では、何を条件に `Put` しますか

正本のイベント項目を複合主キー `(streamID, version)` で識別します。`version` はイベントの**集約内連番（版）**に対応します。期待版 3 の取消を保存するなら、`(r-1, 3)` が未作成のときだけ `PutItem` を通します。条件式 `attribute_not_exists(streamID)` は、指定した複合主キーで識別される一つの項目に評価されます。別の連番に同じ `streamID` があっても、対象の組が空なら書き込めます。[複合主キーの条件付き Put](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Expressions.ConditionExpressions.html)

全員が期待版と同じ番号から欠番なく追記し、イベント項目を上書き・削除しない前提なら、追記済みの履歴に基づく古い判断は、同じキーへの追記で競合します。一つのコマンドの複数イベントを原子的に残す場合は、条件付き `Put` を一つの `TransactWriteItems` に入れます。最新版を既知のキーから一回で読みたい場合は、版項目を追加し、イベント項目と一緒に条件付きで更新できます。[トランザクションの書き込み条件](https://docs.aws.amazon.com/amazondynamodb/latest/APIReference/API_TransactWriteItems.html)

集約の復元ではイベント表を `streamID` で絞り、数値のソートキー `version` 順に読みます。必要ならベーステーブルを強い整合性で読み、それでも後から別の依頼が追記できるため、最後は条件付き `Put` で競合を確かめます。投影側ではイベント項目の追加を受けて残席や予約一覧を更新します。複数イベントを一つのトランザクションで書いても、Streams には別の時点に届くことがあります。一括で見せる必要があれば、事実を一項目で表すか、グループの全件がそろってから投影します。[キー条件と並び順](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Query.KeyConditionExpressions.html)、[読み取り整合性](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/HowItWorks.ReadConsistency.html)、[通知への伝播](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/transaction-apis.html)

<a id="resume"></a>

## 残席 3 で止まったとき、「980」の代わりに何を保存しますか

**KurrentDB で Catch-up subscription を使うなら、処理位置は投影先で保存します。** `$all` を読む場合は、例の全体位置 980 に当たる `commit` と `prepare` を残席 3 と一緒に確定します。Go クライアント v1.1 の購読で指定する位置は**排他的**です。その位置にあるイベントの次から届くため、全体位置 981 に当たるイベントを適用して残席 2 にし、全体位置 1000 までの残りを反映します。RDB で同じことをするには、[確定順を欠落なく追う方法](講義2.md#read-order)を選びます。[KurrentDB の全体位置](https://docs.kurrent.io/clients/golang/v1.1/reading-events)、[Catch-up subscription の開始位置](https://docs.kurrent.io/clients/golang/v1.1/subscriptions#subscribing-from-a-position)

サーバーが購読グループの処理位置を持つ **persistent subscription** では、処理済みの通知を ACK で返します。サーバー側のチェックポイントは ACK ごとに書かれるとは限らず、再配信や順序の逆転が起こりえます。投影のバックアップを 980 時点へ戻しても、外部の処理位置は一緒には戻りません。投影側に保持した安全な処理位置から別の購読で読み直すなど、復旧の起点をそろえます。[サーバー側のチェックポイント・ACK・順序](https://docs.kurrent.io/server/v26.2/features/persistent-subscriptions)

**DynamoDB Streams では、ストリームの識別子とシャードごとのシーケンス番号を投影先に持ちます。** この例の全体位置 980 までの反映済み範囲を示すのは、シャード別の処理位置の組です。直接読む構成なら、処理位置が有効な間はシャードごとに `AFTER_SEQUENCE_NUMBER` で続きへ進みます。シャード分割時は親を処理してから子へ進みます。全体位置 980 までと対応する処理位置の組があり、後続の業務イベントが 20 件なら、その 20 件を適用できます。直接読み出す構成の進捗は購読側の保存で管理します。[DynamoDB Streams のシャードと保持期間](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Streams.html)、[シャード位置の指定](https://docs.aws.amazon.com/amazondynamodb/latest/APIReference/API_streams_GetShardIterator.html)

DynamoDB Streams の保持期間は 24 時間です。過ぎた区間は、保持している正本のイベント項目から復元します。例えば枠別の残席なら、投影側に枠ごとの適用済み集約内連番も持たせ、正本の枠ストリームから未適用のものだけ補えます。投影全体を再構築するには、対象ストリームを漏れなく列挙できることと、再生とライブ配信の切り替えで隙間を作らないことが条件です。例えば、書き込みの受付を一時保留できる構成なら、その間に対象と末尾の集約内連番を確定し、新しい通知を受け取れる状態にしてから受付を再開できます。再生中に届いた通知は後でストリームごとに集約内連番の順に適用します。[保持期間](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Streams.html)、[パーティションごとの履歴取得](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Query.KeyConditionExpressions.html)

<a id="delivery"></a>

## ACK を後に送れば、残席は必ず正しくなりますか

残席 3 から全体位置 981 のイベントを受けたら、**投影先の一つのトランザクションで残席 2、適用済みイベント ID、進められる処理位置を確定し、そこで成功が確認できてから ACK を送ります。** 確定前に止まれば、再配信で適用します。確定後に ACK が失われれば、再配信を ID で見分けて再減算せず、ACK を返します。ID がソース内でしか一意でなければ、ソース ID を含めた組で記録します。投影先の更新が巻き戻せる範囲に、この保証が及びます。

`lastVersion` より大きいイベントだけを適用する方式は、比較する集約内連番が同じストリームに属し、必要な途中の事実も反映済みであることを前提にします。

| 何が起きますか | 大きい集約内連番だけを適用すると何が壊れますか | どう回復しますか |
| --- | --- | --- |
| 同じイベントが再配信される | 再減算すると 全体位置 981 のイベントだけで残席が 3 → 2 → 1 になります。 | 処理済み ID の一意制約を適用と同じトランザクションに入れます。 |
| 同じ枠の集約内連番 42 が 41 より先に届く | 別の局面で 41 が確保で −1、42 が解放で +1 だとします。42 を先に足して 41 を捨てると、残席 3 が 4 になります。 | 差分を適用するなら、順に適用できるまで後続を保留し、正本から 41 を読み直して 41、42 の順で適用します。 |
| 途中の通知が欠落する | 42 まで到達しても、必要な 41 が反映済みとは限りません。 | 連続して適用できたところまでを処理位置として確定します。欠けたイベントを正本から補い、補えない場合は整合したバックアップまたは全履歴から再構築します。 |
| 予約と枠の両方から通知が来る | 枠の集約内連番 40 を記録した後で予約の集約内連番 4 が来ると、別の履歴の小さい番号を古いものと誤認します。 | 集約内連番は送信元のストリームごと、処理位置は購読・シャードなどの担当ごとに分けます。因果が必要な表示は、対応する事実がそろうまで受付中などの状態を使います。 |

連番による穴の検知は、対象ストリームの全イベントを順序検査に通し、連番が途切れない構成で使えます。無関係なイベントを購読時に除外するなら、連番の差だけで欠落を決めず、必要に応じて正本で確認します。上の方法は差分イベントを扱うものです。例えば一つの枠の完全な残席を載せたイベントだけで残席を置き換えるなら、同じ枠の新しい集約内連番の値で古い値を置き換えられます。失った途中のイベントから通知を出す必要がある場合には、その事実も別に回収します。

## ネットワークが切れたとき、どこまで約束できますか

| 確認できた境界 | 何を言えますか |
| --- | --- |
| RDB のコミット成功 | その DB と構成が保証する範囲で追記が確定しました。別ノードへの切替でも保持されるかは、採用する同期・非同期レプリケーションと障害の範囲で決まります。 |
| KurrentDB のクラスターで追記成功 | KurrentDB 26.0 の公式資料では、リーダー自身のディスクへの永続化、過半数のノードへの複製、リーダーでの索引更新を済ませてから成功を返します。過半数がそろわない分断では、この条件で新規の成功を返せません。[クラスターの書き込み確認](https://docs.kurrent.io/server/v26.0/configuration/cluster#leader) |
| DynamoDB の書き込みで HTTP 200 を受信 | 公式資料では書き込みが成功し、永続化されています。ここでのトランザクション保証は呼び出したリージョン内で、変更通知や別リージョンの読み取りが同時に追いつくという保証はありません。[書き込み成功と読み取り整合性](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/HowItWorks.ReadConsistency.html)、[トランザクションのリージョン境界](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/transaction-apis.html) |
| 書き込みの応答が届かない | 失敗と確定成功のどちらもありえます。依頼 ID を再利用し、正本で結果を確認できる設計にします。 |

例えば DynamoDB の `ClientRequestToken` は同じトランザクションの再試行に使えますが、有効期間は 10 分です。長く再照合する業務なら、依頼 ID と結果の対応を正本と一緒に保持します。投影先への通信が切れた場合は、正本が確定できても画面は以前の残席を表示し続けます。残席の最終判断は、引き続き枠の正本の版で行います。[DynamoDB トランザクションの冪等性](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/transaction-apis.html)

## どの構成から考えればよいでしょうか

- **RDB** は、チームが RDB を運用しており、投影と処理位置を同じトランザクションに入れたいときの出発点です。そこから別 DB に分けるなら、処理位置を失わずに再開できる購読と、分離して得たい運用上の利点を確認します。
- **KurrentDB** は、集約単位の期待版付き追記と、履歴の購読・再生を専用ストアに任せたいときに候補になります。どの処理位置を投影先に保存し、ACK が失われたらどうやり直すかは投影ごとに決めます。
- **DynamoDB** は、集約 ID と版で履歴を引けること、書き込み側のトランザクションを同一リージョンに収められることが合うときに候補になります。変更通知の保持期間を超える復元や、複数ストリームをまたぐ順序の扱いまで設計に含めます。

比較の出発点は、**どの版で予約を判断できればよいか、画面がどれだけ遅れてよいか、どれだけ長く停止しても何から復元するか**です。実環境での遅延や復旧時間は、処理量、構成、保持期間に左右されます。採用する SDK と設定を組み合わせたときの動作は、公式文書からは分かりません。
