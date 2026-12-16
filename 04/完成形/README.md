# 第4章の Java の完成形

第4章は6つのテーマから選べます。迷ったら「二口座を一括更新する送金」から読んでください。

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` 側です。

| テーマ | 答える問い | 最初に読むファイル | 選んだ理由と違い |
| --- | --- | --- | --- |
| [二口座を一括更新する送金](二口座を一括更新する送金/) | 二口座の残高をまとめて確定するにはどうしますか。 | [MoneyTransferApplicationService.java](二口座を一括更新する送金/MoneyTransferApplicationService.java) | 二件目の保存に失敗した場合も、二口座の残高を元に戻せる境界を結合テストで確認できます。 |
| [返金まで追う送金サーガ](返金まで追う送金サーガ/) | 引き落としの確定後に入金を拒否されたら、何を待って失敗を確定しますか。 | [TransferProcessingSaga.java](返金まで追う送金サーガ/TransferProcessingSaga.java) | 講義で扱う補償の部分例です。返金済みイベントを待つ境界を確認できます。 |
| [評価の記録と件数の照会](評価の記録と件数の照会/) | 一人分の評価を判断しながら、文書全体の評価数をどう照会しますか。 | [HelpfulAggregateAdapter.java](評価の記録と件数の照会/HelpfulAggregateAdapter.java) | 評価の集約と文書単位の投影を、照会まで一続きで追えます。 |
| [評価の解除を拒否する二つの表し方](評価の解除を拒否する二つの表し方/) | 解除済みの評価を再び解除しようとしたとき、呼び手に拒否をどう伝えますか。 | [Helpful.java](評価の解除を拒否する二つの表し方/Helpful.java) | 同じ拒否を例外で伝える版と結果型で返す版を比較する独立した例です。 |
| [注文の在庫確保と解放](注文の在庫確保と解放/) | 注文した全商品を確保できないとき、何を解放しますか。 | [OrderController.java](注文の在庫確保と解放/OrderController.java) | 逐次サーガは、注文と倉庫を実際に接続する結合テストで、確定と取消の両方を確かめられます。 |
| [請求書の明細と合計](請求書の明細と合計/) | 明細を追加したとき、合計金額をどこでそろえますか。 | [Invoice.java](請求書の明細と合計/Invoice.java) | 単一集約の独立した例です。明細と新しい合計を一つのイベントで反映します。 |

## 二口座を一括更新する送金

サービスを呼び出す本番用の入口と永続化の実装はこの例にありません。結合テストが入口を呼び、テスト側のリポジトリでロールバックを確かめます。
[保存失敗時のロールバック](../src/test/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferTransactionIntegrationTest.java)・[判定の単体テスト](../src/test/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferServiceTest.java)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [MoneyTransferApplicationService.java](二口座を一括更新する送金/MoneyTransferApplicationService.java) | 一つのトランザクション内で両口座を取得し、判断後に保存します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferApplicationService.java) |
| 2 | [AccountRepository.java](二口座を一括更新する送金/AccountRepository.java) | 口座の現在状態を取得・保存する契約です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/AccountRepository.java) |
| 3 | [AccountNotFoundException.java](二口座を一括更新する送金/AccountNotFoundException.java) | 送金元または送金先の口座が見つからないことを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/AccountNotFoundException.java) |
| 4 | [MoneyTransferService.java](二口座を一括更新する送金/MoneyTransferService.java) | 異なる二口座への引き落としと入金をまとめます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/MoneyTransferService.java) |
| 5 | [Account.java](二口座を一括更新する送金/Account.java) | 残高不足を判断し、引き落としまたは入金を反映します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/Account.java) |
| 6 | [InsufficientBalanceException.java](二口座を一括更新する送金/InsufficientBalanceException.java) | 引き落とせない理由を呼び手へ伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/InsufficientBalanceException.java) |
| 7 | [AccountId.java](二口座を一括更新する送金/AccountId.java) | 送金元と送金先の口座を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/AccountId.java) |
| 8 | [Money.java](二口座を一括更新する送金/Money.java) | 残高と送金額の計算を担います。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/Money.java) |

## 返金まで追う送金サーガ

サーガの部分例です。登録イベントを発行する入口、サーガが送る口座・送金コマンドの受け手、入金拒否イベントの発行元は本番コードにありません。サーガのテストはイベントを与え、次に送るコマンドを検査します。
`_39` の口座集約は独立した例です。口座が判断・反映する型を共有しており、入金は成功イベントを返します。口座とサーガはコマンドで配線されていません。 [口座側の import](../src/main/java/org/example/cqrsesbooksamples/chapter04/_39/Account.java#L3-L11)・[サーガ側の import](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSaga.java#L9-L20)
[サーガの分岐と補償](../src/test/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSagaTest.java)・[送金集約の状態遷移](../src/test/java/org/example/cqrsesbooksamples/chapter04/_37/TransferTest.java)・[口座の判断と復元](../src/test/java/org/example/cqrsesbooksamples/chapter04/_39/EventSourcedAccountTest.java)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [TransferProcessingSaga.java](返金まで追う送金サーガ/TransferProcessingSaga.java) | 送金の登録から引き落とし、入金、返金、終了の指示を進めます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferProcessingSaga.java) |
| 2 | [Transfer.java](返金まで追う送金サーガ/Transfer.java) | 送金の登録・完了・失敗を決め、イベントから状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/Transfer.java) |
| 3 | [TransferRegisteredEvent.java](返金まで追う送金サーガ/TransferRegisteredEvent.java) | サーガの開始に要る二口座と送金額を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferRegisteredEvent.java) |
| 4 | [DebitAccountCommand.java](返金まで追う送金サーガ/DebitAccountCommand.java) | 送金元に引き落としを依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/commands/DebitAccountCommand.java) |
| 5 | [Account.java](返金まで追う送金サーガ/Account.java) | 口座残高から引き落としを判断し、入金と返金のイベントも返す独立した口座例です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_39/Account.java) |
| 6 | [AccountDebitedEvent.java](返金まで追う送金サーガ/AccountDebitedEvent.java) | 引き落としが済み、入金へ進めることを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/events/AccountDebitedEvent.java) |
| 7 | [AccountDebitFailedEvent.java](返金まで追う送金サーガ/AccountDebitFailedEvent.java) | 引き落としを拒否し、返金が不要であることを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/events/AccountDebitFailedEvent.java) |
| 8 | [CreditAccountCommand.java](返金まで追う送金サーガ/CreditAccountCommand.java) | 送金先に入金を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/commands/CreditAccountCommand.java) |
| 9 | [AccountCreditedEvent.java](返金まで追う送金サーガ/AccountCreditedEvent.java) | 入金が済み、送金を完了できることを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/events/AccountCreditedEvent.java) |
| 10 | [AccountCreditFailedEvent.java](返金まで追う送金サーガ/AccountCreditFailedEvent.java) | 入金できず、引き落とし済みの金額を返す必要があることを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/events/AccountCreditFailedEvent.java) |
| 11 | [RefundAccountCommand.java](返金まで追う送金サーガ/RefundAccountCommand.java) | 引き落とした金額を送金元へ返すよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/commands/RefundAccountCommand.java) |
| 12 | [AccountRefundedEvent.java](返金まで追う送金サーガ/AccountRefundedEvent.java) | 返金が済み、送金を失敗として終了できることを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/events/AccountRefundedEvent.java) |
| 13 | [CompleteTransferCommand.java](返金まで追う送金サーガ/CompleteTransferCommand.java) | 送金の完了を記録するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/commands/CompleteTransferCommand.java) |
| 14 | [TransferCompletedEvent.java](返金まで追う送金サーガ/TransferCompletedEvent.java) | 送金が完了した事実を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferCompletedEvent.java) |
| 15 | [FailTransferCommand.java](返金まで追う送金サーガ/FailTransferCommand.java) | 送金の失敗を記録するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/commands/FailTransferCommand.java) |
| 16 | [TransferFailedEvent.java](返金まで追う送金サーガ/TransferFailedEvent.java) | 送金の失敗と理由を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferFailedEvent.java) |
| 17 | [AccountEvent.java](返金まで追う送金サーガ/AccountEvent.java) | 口座の操作結果を表すイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/events/AccountEvent.java) |
| 18 | [TransferEvent.java](返金まで追う送金サーガ/TransferEvent.java) | 送金の状態を復元するイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferEvent.java) |
| 19 | [TransferStatus.java](返金まで追う送金サーガ/TransferStatus.java) | 送金が処理中・完了・失敗のどれかを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferStatus.java) |
| 20 | [TransferId.java](返金まで追う送金サーガ/TransferId.java) | 口座側の結果を元の送金に関連付けます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_37/TransferId.java) |
| 21 | [AccountId.java](返金まで追う送金サーガ/AccountId.java) | それぞれの口座を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/AccountId.java) |
| 22 | [Money.java](返金まで追う送金サーガ/Money.java) | 操作間で同じ金額を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/Money.java) |

## 評価の記録と件数の照会

文書作成と評価のコマンドを送る本番用の入口はこの例にありません。結合テストがコマンドを送り、照会結果まで確認します。
[登録から評価件数まで](../src/test/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentHelpfulIntegrationTest.java)・[件数更新の競合](../src/test/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentViewConcurrencyTest.java)・[イベントプロセッサの登録](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)・[アプリケーション設定](../src/main/resources/application.properties)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [HelpfulAggregateAdapter.java](評価の記録と件数の照会/HelpfulAggregateAdapter.java) | 評価コマンドを受け、イベントを適用して利用者ごとの状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulAggregateAdapter.java) |
| 2 | [MarkAsHelpfulCommand.java](評価の記録と件数の照会/MarkAsHelpfulCommand.java) | 対象の文書と利用者を指定して評価の操作を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/MarkAsHelpfulCommand.java) |
| 3 | [UnmarkAsHelpfulCommand.java](評価の記録と件数の照会/UnmarkAsHelpfulCommand.java) | 対象の利用者の評価を解除するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/UnmarkAsHelpfulCommand.java) |
| 4 | [HelpfulId.java](評価の記録と件数の照会/HelpfulId.java) | 一人分の評価を文書 ID と利用者 ID の組で識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulId.java) |
| 5 | [Helpful.java](評価の記録と件数の照会/Helpful.java) | 現在の評価から、新たに評価するか解除するかを判断します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/Helpful.java) |
| 6 | [HelpfulEvent.java](評価の記録と件数の照会/HelpfulEvent.java) | 評価の復元に使うイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulEvent.java) |
| 7 | [HelpfulMarkedEvent.java](評価の記録と件数の照会/HelpfulMarkedEvent.java) | 一人分の評価が付いたことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulMarkedEvent.java) |
| 8 | [HelpfulUnmarkedEvent.java](評価の記録と件数の照会/HelpfulUnmarkedEvent.java) | 一人分の評価が外れたことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulUnmarkedEvent.java) |
| 9 | [CreateDocumentCommand.java](評価の記録と件数の照会/CreateDocumentCommand.java) | 照会の対象となる文書の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/CreateDocumentCommand.java) |
| 10 | [DocumentAggregateAdapter.java](評価の記録と件数の照会/DocumentAggregateAdapter.java) | 文書の作成イベントを適用し、文書集約を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentAggregateAdapter.java) |
| 11 | [Document.java](評価の記録と件数の照会/Document.java) | 文書の作成を決め、イベントから状態を組み立てます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/Document.java) |
| 12 | [DocumentEvent.java](評価の記録と件数の照会/DocumentEvent.java) | 文書集約を復元するイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentEvent.java) |
| 13 | [DocumentCreatedEvent.java](評価の記録と件数の照会/DocumentCreatedEvent.java) | 評価件数の投影を初期化する文書作成の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentCreatedEvent.java) |
| 14 | [DocumentViewProjection.java](評価の記録と件数の照会/DocumentViewProjection.java) | 文書作成と評価・解除を購読し、照会用の行へ反映します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentViewProjection.java) |
| 15 | [DocumentViewRepository.java](評価の記録と件数の照会/DocumentViewRepository.java) | 評価件数を DB の更新式で加減します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentViewRepository.java) |
| 16 | [DocumentView.java](評価の記録と件数の照会/DocumentView.java) | 文書の内容と評価件数を保持する読み取りモデルです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentView.java) |
| 17 | [DocumentQueryController.java](評価の記録と件数の照会/DocumentQueryController.java) | 文書 ID を受け取り、照会結果を HTTP で返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentQueryController.java) |
| 18 | [FindDocumentViewQuery.java](評価の記録と件数の照会/FindDocumentViewQuery.java) | 指定した文書の読み取りモデルを要求します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/FindDocumentViewQuery.java) |
| 19 | [DocumentQueryHandler.java](評価の記録と件数の照会/DocumentQueryHandler.java) | 投影済みの文書を取得し、照会結果を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/DocumentQueryHandler.java) |
| 20 | [AxonExceptionAdvice.java](評価の記録と件数の照会/AxonExceptionAdvice.java) | 宛先の集約が見つからない場合の HTTP 応答を定めます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/AxonExceptionAdvice.java) |
| 21 | [PooledProcessorDefaultConfig.java](評価の記録と件数の照会/PooledProcessorDefaultConfig.java) | 投影に使うストリーミングイベントプロセッサの既定を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/PooledProcessorDefaultConfig.java) |

## 評価の解除を拒否する二つの表し方

二つの独立した例で、解除済みの評価をもう一度解除しようとしたときの返し方を比べます。どちらも同じ評価 ID を使い、解除が成立したときに限り解除イベントを返します。テストが集約を直接呼びます。これらの版を使ってコマンドを受けたり、戻り値をイベントとして発行したりする処理は原典にありません。

閲覧用の `Helpful.java` は `_09` の例外版です。閲覧用の `Helpful（結果型）.java` の原典は `_11` の `Helpful.java` で、クラス名はどちらも `Helpful` です。例外版の「削除済み」は旧紙面の掲載箇所を指し、比較に使う実装は原典に残っています。

[例外版が共有する型の import](../src/main/java/org/example/cqrsesbooksamples/chapter04/_09/Helpful.java#L3-L4)・[結果型版が共有する型の import](../src/main/java/org/example/cqrsesbooksamples/chapter04/_11/Helpful.java#L4-L5)・[例外版のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter04/_09/HelpfulDomainExceptionTest.java)・[結果型版のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter04/_11/HelpfulEitherTest.java)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [Helpful.java](評価の解除を拒否する二つの表し方/Helpful.java) | 解除済みなら例外を投げ、評価済みなら解除イベントを返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_09/Helpful.java) |
| 2 | [HelpfulDomainException.java](評価の解除を拒否する二つの表し方/HelpfulDomainException.java) | 解除済みという拒否を専用の例外で伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_09/HelpfulDomainException.java) |
| 3 | [Helpful（結果型）.java](評価の解除を拒否する二つの表し方/Helpful（結果型）.java) | 同じ判断を行い、拒否と解除イベントを一つの結果型の二つの分岐で返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_11/Helpful.java) |
| 4 | [DomainError.java](評価の解除を拒否する二つの表し方/DomainError.java) | 結果型の失敗側で扱うドメインエラーの契約です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_11/DomainError.java) |
| 5 | [AlreadyUnmarkedError.java](評価の解除を拒否する二つの表し方/AlreadyUnmarkedError.java) | 拒否の理由と、すでに解除された評価の識別子を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_11/AlreadyUnmarkedError.java) |
| 6 | [HelpfulId.java](評価の解除を拒否する二つの表し方/HelpfulId.java) | 文書と利用者の組で、どの評価への操作かを識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulId.java) |
| 7 | [HelpfulUnmarkedEvent.java](評価の解除を拒否する二つの表し方/HelpfulUnmarkedEvent.java) | どちらの例でも解除が成立したときに返す事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulUnmarkedEvent.java) |
| 8 | [HelpfulEvent.java](評価の解除を拒否する二つの表し方/HelpfulEvent.java) | 解除イベントが実装する評価イベントの共通の契約です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_01/HelpfulEvent.java) |

## 注文の在庫確保と解放

注文の入口は `_28` 版です。依頼ハンドラが `_20` の数量を照会して `_29` の注文作成を送り、`_32` の逐次サーガが注文イベントから在庫確保を続けます。 [依頼ハンドラの import](../src/main/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandHandler.java#L9-L12)・[サーガの import](../src/main/java/org/example/cqrsesbooksamples/chapter04/_32/OrderProcessingSaga.java#L12-L19)
結合テストは注文作成コマンドから先をつなぎます。商品登録・入庫のコマンドもテストが直接送ります。照会用の投影が反映するのは商品作成と入庫です。在庫の確保・解放を投影する購読先はこの例にありません。
`ProductInventoryView` と `InventoryQueryController` の「削除済み」は旧紙面の掲載箇所を指す注記です。原典に残る投影・照会の経路を読むために載せています。
[結合テストの構成](../src/test/java/org/example/cqrsesbooksamples/chapter04/EndToEndTestApplication.java)・[注文の確定と取消](../src/test/java/org/example/cqrsesbooksamples/chapter04/OrderSagaEndToEndTest.java)・[HTTP 入口のコマンド送出](../src/test/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandGatewayTest.java)・[事前照会と注文作成](../src/test/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandHandlerTest.java)・[イベントプロセッサの登録](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)・[アプリケーション設定](../src/main/resources/application.properties)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [OrderController.java](注文の在庫確保と解放/OrderController.java) | 注文の HTTP リクエストを依頼コマンドにして送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_28/OrderController.java) |
| 2 | [CreateOrderRequest.java](注文の在庫確保と解放/CreateOrderRequest.java) | 注文の入口で明細を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_27/CreateOrderRequest.java) |
| 3 | [CreateOrderRequestCommand.java](注文の在庫確保と解放/CreateOrderRequestCommand.java) | 集約への注文作成を組み立てるよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_28/CreateOrderRequestCommand.java) |
| 4 | [OrderCommandHandler.java](注文の在庫確保と解放/OrderCommandHandler.java) | 投影で在庫を事前照会してから注文作成を指示します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_28/OrderCommandHandler.java) |
| 5 | [GetInventoryQuery.java](注文の在庫確保と解放/GetInventoryQuery.java) | 商品の在庫数を照会します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/GetInventoryQuery.java) |
| 6 | [InventoryQueryResult.java](注文の在庫確保と解放/InventoryQueryResult.java) | 投影で確認できた数量を事前照会の結果として返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryQueryResult.java) |
| 7 | [InsufficientInventoryException.java](注文の在庫確保と解放/InsufficientInventoryException.java) | 事前照会時点で数量が足りないことを返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_27/InsufficientInventoryException.java) |
| 8 | [CreateOrderCommand.java](注文の在庫確保と解放/CreateOrderCommand.java) | 在庫確保を始める注文の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/CreateOrderCommand.java) |
| 9 | [OrderAggregateAdapter.java](注文の在庫確保と解放/OrderAggregateAdapter.java) | 注文コマンドを受け、注文イベントを適用します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderAggregateAdapter.java) |
| 10 | [Order.java](注文の在庫確保と解放/Order.java) | 同一商品の数量をまとめ、注文の作成・確定・取消を判断します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/Order.java) |
| 11 | [OrderLine.java](注文の在庫確保と解放/OrderLine.java) | 商品と要求数量を一つの明細で表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderLine.java) |
| 12 | [OrderCreatedEvent.java](注文の在庫確保と解放/OrderCreatedEvent.java) | 逐次サーガを始めるために注文 ID と明細を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderCreatedEvent.java) |
| 13 | [OrderProcessingSaga.java](注文の在庫確保と解放/OrderProcessingSaga.java) | 確保結果ごとに次の明細へ進み、失敗すれば確保済み分を解放します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_32/OrderProcessingSaga.java) |
| 14 | [ReserveInventoryCommand.java](注文の在庫確保と解放/ReserveInventoryCommand.java) | 注文の明細に必要な在庫数の確保を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ReserveInventoryCommand.java) |
| 15 | [InventoryAggregateAdapter.java](注文の在庫確保と解放/InventoryAggregateAdapter.java) | 入庫・確保・解放のコマンドを受け、在庫イベントを適用します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryAggregateAdapter.java) |
| 16 | [Inventory.java](注文の在庫確保と解放/Inventory.java) | 確保時点の空き数量で可否を判断し、解放時に注文の確保記録を外します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/Inventory.java) |
| 17 | [InventoryId.java](注文の在庫確保と解放/InventoryId.java) | 商品から対象の在庫集約を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryId.java) |
| 18 | [InventoryReservedEvent.java](注文の在庫確保と解放/InventoryReservedEvent.java) | 在庫を確保でき、次の明細へ進めることを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryReservedEvent.java) |
| 19 | [InventoryReservationFailedEvent.java](注文の在庫確保と解放/InventoryReservationFailedEvent.java) | 確保できず、すでに確保した分の解放が必要なことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryReservationFailedEvent.java) |
| 20 | [ReleaseInventoryCommand.java](注文の在庫確保と解放/ReleaseInventoryCommand.java) | 指定の注文が確保していた数量の解放を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ReleaseInventoryCommand.java) |
| 21 | [InventoryReleasedEvent.java](注文の在庫確保と解放/InventoryReleasedEvent.java) | 在庫を解放した事実を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryReleasedEvent.java) |
| 22 | [CompleteOrderCommand.java](注文の在庫確保と解放/CompleteOrderCommand.java) | 全明細を確保した注文の確定を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/CompleteOrderCommand.java) |
| 23 | [OrderCompletedEvent.java](注文の在庫確保と解放/OrderCompletedEvent.java) | 注文が確定した結果を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderCompletedEvent.java) |
| 24 | [CancelOrderCommand.java](注文の在庫確保と解放/CancelOrderCommand.java) | 確保できなかった注文の取消を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/CancelOrderCommand.java) |
| 25 | [OrderCancelledEvent.java](注文の在庫確保と解放/OrderCancelledEvent.java) | 注文を取り消した結果を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderCancelledEvent.java) |
| 26 | [OrderEvent.java](注文の在庫確保と解放/OrderEvent.java) | 注文集約を復元するイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderEvent.java) |
| 27 | [OrderStatus.java](注文の在庫確保と解放/OrderStatus.java) | 注文が処理中・確定・取消のどれかを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_29/OrderStatus.java) |
| 28 | [CreateProductCommand.java](注文の在庫確保と解放/CreateProductCommand.java) | 在庫を扱う商品を登録するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/CreateProductCommand.java) |
| 29 | [ProductAggregateAdapter.java](注文の在庫確保と解放/ProductAggregateAdapter.java) | 商品登録コマンドを受け、商品イベントを適用します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductAggregateAdapter.java) |
| 30 | [Product.java](注文の在庫確保と解放/Product.java) | 商品名と価格を検査し、登録イベントから商品を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/Product.java) |
| 31 | [ProductEvent.java](注文の在庫確保と解放/ProductEvent.java) | 商品集約を復元するイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductEvent.java) |
| 32 | [ProductCreatedEvent.java](注文の在庫確保と解放/ProductCreatedEvent.java) | 倉庫の投影に商品名と価格を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductCreatedEvent.java) |
| 33 | [AddInventoryCommand.java](注文の在庫確保と解放/AddInventoryCommand.java) | 対象商品に在庫を追加するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/AddInventoryCommand.java) |
| 34 | [InventoryCreatedEvent.java](注文の在庫確保と解放/InventoryCreatedEvent.java) | 初回の入庫で在庫と数量が登録されたことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryCreatedEvent.java) |
| 35 | [InventoryAddedEvent.java](注文の在庫確保と解放/InventoryAddedEvent.java) | 既存の在庫に数量を追加したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryAddedEvent.java) |
| 36 | [InventoryEvent.java](注文の在庫確保と解放/InventoryEvent.java) | 在庫集約を復元するイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryEvent.java) |
| 37 | [ProductInventoryProjection.java](注文の在庫確保と解放/ProductInventoryProjection.java) | 商品登録と入庫を購読し、照会用の商品情報と数量を更新します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductInventoryProjection.java) |
| 38 | [ProductInventoryView.java](注文の在庫確保と解放/ProductInventoryView.java) | 商品情報と入庫時点の数量を保持する読み取りモデルです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductInventoryView.java) |
| 39 | [ProductInventoryViewRepository.java](注文の在庫確保と解放/ProductInventoryViewRepository.java) | 商品と在庫の投影を保存・取得します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductInventoryViewRepository.java) |
| 40 | [ProductInventoryQueryHandler.java](注文の在庫確保と解放/ProductInventoryQueryHandler.java) | 注文前の数量照会と、商品情報を含む照会に答えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductInventoryQueryHandler.java) |
| 41 | [InventoryQueryController.java](注文の在庫確保と解放/InventoryQueryController.java) | 商品情報と在庫数を返す HTTP の照会入口です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/InventoryQueryController.java) |
| 42 | [GetProductInventoryQuery.java](注文の在庫確保と解放/GetProductInventoryQuery.java) | 指定商品の情報と数量の照会を要求します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/GetProductInventoryQuery.java) |
| 43 | [ProductInventoryQueryResult.java](注文の在庫確保と解放/ProductInventoryQueryResult.java) | 照会した商品名・価格・数量を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductInventoryQueryResult.java) |
| 44 | [ProductInventoryResponse.java](注文の在庫確保と解放/ProductInventoryResponse.java) | 商品情報と数量を HTTP の応答に載せます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_20/ProductInventoryResponse.java) |
| 45 | [PooledProcessorDefaultConfig.java](注文の在庫確保と解放/PooledProcessorDefaultConfig.java) | 投影などを処理するストリーミングイベントプロセッサの既定を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/PooledProcessorDefaultConfig.java) |

## 請求書の明細と合計

請求書のドメインモデルの独立した例です。コマンド送信・受信の入口や、イベント保存・配信の接続はありません。テストが集約を呼び、明細追加のイベントを反映します。
[明細と合計のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter04/_40/InvoiceTest.java)・[金額型を共有する import](../src/main/java/org/example/cqrsesbooksamples/chapter04/_40/Invoice.java#L7)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [Invoice.java](請求書の明細と合計/Invoice.java) | 明細追加を決める際に新しい合計を計算し、同じイベントで両方を反映します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_40/Invoice.java) |
| 2 | [InvoiceLineAddedEvent.java](請求書の明細と合計/InvoiceLineAddedEvent.java) | 追加した明細と更新後の合計金額を一つの事実で伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_40/InvoiceLineAddedEvent.java) |
| 3 | [InvoiceLine.java](請求書の明細と合計/InvoiceLine.java) | 請求書に記録される一明細を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_40/InvoiceLine.java) |
| 4 | [InvoiceId.java](請求書の明細と合計/InvoiceId.java) | イベントが属する請求書を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_40/InvoiceId.java) |
| 5 | [ProductId.java](請求書の明細と合計/ProductId.java) | 明細が指す商品を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_40/ProductId.java) |
| 6 | [Money.java](請求書の明細と合計/Money.java) | 単価と数量から小計を計算し、既存の合計に加えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_34/Money.java) |

## 番号別の参照先

| 番号 | 掲載範囲と理由 |
| --- | --- |
| `_01` | 「評価の記録と件数の照会」に採用。評価 ID と解除イベントの型は拒否の比較例でも共有します。 |
| `_09` | 「評価の解除を拒否する二つの表し方」に採用。専用例外で二重解除を拒否します。 |
| `_11` | 「評価の解除を拒否する二つの表し方」に採用。結果型の失敗側で二重解除を伝えます。 |
| `_15` | テスト内の読み取り方式の比較例です。[SQL を実行するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter04/_15/TraditionalTablesQueryTest.java)・[テーブル定義](../snippets/traditional-tables.sql)・[照会 SQL](../snippets/join-aggregation-query.sql) |
| `_20` | 「注文の在庫確保と解放」に採用。在庫の判断と投影を受け持ちます。 |
| `_22` | 入庫を切り出した比較例です。注文のテーマでは確保・解放も扱う `_20` を読みます。 |
| `_27` | 入口の入力と例外を採用。事前照会を HTTP の入口に置く版は比較例です。 |
| `_28` | 「注文の在庫確保と解放」に採用。事前照会を依頼ハンドラが受け持ちます。 |
| `_29` | 「注文の在庫確保と解放」に採用。注文の作成・確定・取消を判断します。 |
| `_32` | 「注文の在庫確保と解放」に採用。倉庫と注文を逐次サーガの結合テストでつなぎます。 |
| `_33` | 確保要求を先にすべて出す並列の比較例です。[並列サーガの原典](../src/main/java/org/example/cqrsesbooksamples/chapter04/_33/OrderProcessingSaga.java)・[応答の順序と補償のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter04/_33/ParallelOrderProcessingSagaTest.java) |
| `_34` | 「二口座を一括更新する送金」に採用。口座 ID と金額は原典で共有しているテーマにも掲載しています。 |
| `_36` | 取得・保存と残高操作の分担を示す旧紙面の比較例です。一括更新はロールバックの結合テストがある `_34` を読みます。 |
| `_37` | 「返金まで追う送金サーガ」に部分例として採用。返金を待つ条件が読めます。 |
| `_39` | 「返金まで追う送金サーガ」に独立した口座例として採用。サーガと共有するイベントを扱います。 |
| `_40` | 「請求書の明細と合計」に独立した集約の例として採用。 |
