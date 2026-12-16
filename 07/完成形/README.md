# 第7章の Java 完成形

支払いの追跡・進行・注文との境界を読む例が七つあります。迷ったら「支払い受付から追跡投影まで」で、一つの相関 ID が受付から履歴に届くまでを読んでください。

| テーマ | 答える問い | 最初に読むファイル | 選んだ理由と他のテーマとの違い |
| --- | --- | --- | --- |
| [支払い受付から追跡投影まで](支払い受付から追跡投影まで/) | 受付で付けた相関 ID は、どう追跡行に届きますか。 | [PaymentsController.java](支払い受付から追跡投影まで/PaymentsController.java) | 受付・集約・設定・イベント別の投影を結合テストがつなぎます。 |
| [相関IDによる汎用追跡](相関IDによる汎用追跡/) | 型ごとに受け口を増やさず、どう履歴を集めますか。 | [PaymentProcessTrackingProjection.java](相関IDによる汎用追跡/PaymentProcessTrackingProjection.java) | 第7講で精読する投影です。未知の型も相関 ID があれば履歴に残します。 |
| [保存済みイベントの照会](保存済みイベントの照会/) | 集約のイベント列と相関で絞る履歴は、どう読み分けますか。 | [PaymentProcessEventStoreQuery.java](保存済みイベントの照会/PaymentProcessEventStoreQuery.java) | イベントストアを二つの方法で読む結合例です。 |
| [サーガによる支払いの進行](サーガによる支払いの進行/) | 承認・拒否・通知済みを待ち、いつ進行を閉じますか。 | [PaymentProcessSaga.java](サーガによる支払いの進行/PaymentProcessSaga.java) | 第7講の中心例です。支払いごとに次の依頼と終了を決めます。 |
| [担当ごとの支払いポリシー](担当ごとの支払いポリシー/) | イベントの内容だけで決まる依頼は、誰が出しますか。 | [CreditPaymentHandler.java](担当ごとの支払いポリシー/CreditPaymentHandler.java) | 第7講でサーガと比べる例です。カード、振込、通知の担当が個別に反応します。 |
| [支払いの途中経過を照会](支払いの途中経過を照会/) | 受付・カード承認・振込依頼・完了の状態を、支払い ID でどう照会しますか。 | [PaymentProcessStatusProjection.java](支払いの途中経過を照会/PaymentProcessStatusProjection.java) | ペイロードの支払い ID で現在状態を更新し、HTTP で取り出す結合例です。 |
| [注文から支払いを起動する契約](注文から支払いを起動する契約/) | 注文と決済の間の契約は、どちらがどの形で持ちますか。 | [PaymentEventHandler.java](注文から支払いを起動する契約/PaymentEventHandler.java) | 注文の事実、決済の HTTP API、支払い依頼のメッセージの三つを比べられます。 |

## 支払い受付から追跡投影まで

HTTP 受付で採った相関 ID を受付イベントへ渡し、追跡行に記録するところまで読めます。投影は承認・振込依頼・完了も受け取りますが、それらの発行元と追跡行を公開する照会はこの構成にありません。集約アダプタの「削除済み（旧 7.7）」は旧紙面の例に対する注記で、リポジトリの結合テストではこのクラスを使います。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [PaymentsController.java](支払い受付から追跡投影まで/PaymentsController.java) | 口座を照会し、相関 ID を開始コマンドとメタデータに載せます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_05/PaymentsController.java) |
| 2 | [PaymentsPostRequest.java](支払い受付から追跡投影まで/PaymentsPostRequest.java) | 受付に必要な口座、金額、決済方式を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentsPostRequest.java) |
| 3 | [GetAccountQuery.java](支払い受付から追跡投影まで/GetAccountQuery.java) | 支払いの開始前に口座の存在を問い合わせます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/GetAccountQuery.java) |
| 4 | [AccountQueryHandler.java](支払い受付から追跡投影まで/AccountQueryHandler.java) | 登録済みの口座を照会結果として返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountQueryHandler.java) |
| 5 | [AccountData.java](支払い受付から追跡投影まで/AccountData.java) | 支払いを依頼できる口座のデータを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountData.java) |
| 6 | [GetAccountQueryResult.java](支払い受付から追跡投影まで/GetAccountQueryResult.java) | 口座が見つかったかを返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/GetAccountQueryResult.java) |
| 7 | [NotFoundException.java](支払い受付から追跡投影まで/NotFoundException.java) | 口座が存在しない受付を失敗にします。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/NotFoundException.java) |
| 8 | [PaymentsPostResponse.java](支払い受付から追跡投影まで/PaymentsPostResponse.java) | 受付結果として追跡に使う ID を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentsPostResponse.java) |
| 9 | [StartPaymentCommand.java](支払い受付から追跡投影まで/StartPaymentCommand.java) | 支払いの開始を集約へ依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/StartPaymentCommand.java) |
| 10 | [AxonConfiguration.java](支払い受付から追跡投影まで/AxonConfiguration.java) | 相関 ID と起点・親メッセージの識別子を伝搬します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_08/AxonConfiguration.java) |
| 11 | [PaymentProcessAggregateAdapter.java](支払い受付から追跡投影まで/PaymentProcessAggregateAdapter.java) | 開始コマンドのメタデータを受付イベントへ引き継ぎます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_07/PaymentProcessAggregateAdapter.java) |
| 12 | [PaymentProcessAcceptedEvent.java](支払い受付から追跡投影まで/PaymentProcessAcceptedEvent.java) | 支払いを受け付けた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessAcceptedEvent.java) |
| 13 | [CreditAcceptedEvent.java](支払い受付から追跡投影まで/CreditAcceptedEvent.java) | カード決済が承認された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/CreditAcceptedEvent.java) |
| 14 | [PaymentProcessCompletedEvent.java](支払い受付から追跡投影まで/PaymentProcessCompletedEvent.java) | 支払いが完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessCompletedEvent.java) |
| 15 | [BankTransferRequestedEvent.java](支払い受付から追跡投影まで/BankTransferRequestedEvent.java) | 振込が依頼された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/BankTransferRequestedEvent.java) |
| 16 | [PaymentProcessEvent.java](支払い受付から追跡投影まで/PaymentProcessEvent.java) | 支払いイベントが共通で持つ支払い ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessEvent.java) |
| 17 | [PaymentProcessId.java](支払い受付から追跡投影まで/PaymentProcessId.java) | 同じ支払いを指す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentProcessId.java) |
| 18 | [AccountId.java](支払い受付から追跡投影まで/AccountId.java) | 支払いを依頼した口座の識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountId.java) |
| 19 | [PaymentMethod.java](支払い受付から追跡投影まで/PaymentMethod.java) | カード決済と銀行振込を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentMethod.java) |
| 20 | [PaymentProcessTrackingProjection.java](支払い受付から追跡投影まで/PaymentProcessTrackingProjection.java) | イベントの種類に応じて状態と履歴を更新します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_09/PaymentProcessTrackingProjection.java) |
| 21 | [PaymentProcessTracker.java](支払い受付から追跡投影まで/PaymentProcessTracker.java) | 相関 ID ごとに最新状態とイベント履歴を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_09/PaymentProcessTracker.java) |
| 22 | [TrackedEvent.java](支払い受付から追跡投影まで/TrackedEvent.java) | 履歴にイベントの型、識別子、発生時刻を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_09/TrackedEvent.java) |
| 23 | [PaymentProcessTrackerRepository.java](支払い受付から追跡投影まで/PaymentProcessTrackerRepository.java) | 相関 ID で追跡行を取得・保存します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_09/PaymentProcessTrackerRepository.java) |
| 24 | [PooledProcessorDefaultConfig.java](支払い受付から追跡投影まで/PooledProcessorDefaultConfig.java) | ストリーミング型の既定と例外伝播を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/PooledProcessorDefaultConfig.java) |

関連するテスト・設定の原典

- [受付・集約・設定・投影をつなぐ起動構成](../src/test/java/org/example/cqrsesbooksamples/chapter07/_04/Chapter07_04TestApplication.java)
- [受付と追跡行の結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_04/MetadataPropagationIntegrationTest.java)
- [既定のプロセッサを取り込む設定](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [シリアライザ設定](../src/main/resources/application.properties)

## 相関IDによる汎用追跡

投影の独立した例です。既知のイベントから状態を導き、未知の型は不明な状態として記録します。相関 ID のないイベントは無視します。入力はテストが作り、発行元・照会の入口との接続は示されていません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [PaymentProcessTrackingProjection.java](相関IDによる汎用追跡/PaymentProcessTrackingProjection.java) | メッセージの相関 ID から状態と履歴を投影します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_10/PaymentProcessTrackingProjection.java) |
| 2 | [PaymentProcessAcceptedEvent.java](相関IDによる汎用追跡/PaymentProcessAcceptedEvent.java) | 支払いを受け付けた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessAcceptedEvent.java) |
| 3 | [CreditAcceptedEvent.java](相関IDによる汎用追跡/CreditAcceptedEvent.java) | カード決済が承認された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/CreditAcceptedEvent.java) |
| 4 | [PaymentProcessCompletedEvent.java](相関IDによる汎用追跡/PaymentProcessCompletedEvent.java) | 支払いが完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessCompletedEvent.java) |
| 5 | [BankTransferRequestedEvent.java](相関IDによる汎用追跡/BankTransferRequestedEvent.java) | 振込が依頼された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/BankTransferRequestedEvent.java) |
| 6 | [PaymentProcessEvent.java](相関IDによる汎用追跡/PaymentProcessEvent.java) | 支払いイベントが共通で持つ支払い ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessEvent.java) |
| 7 | [PaymentProcessId.java](相関IDによる汎用追跡/PaymentProcessId.java) | 同じ支払いを指す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentProcessId.java) |
| 8 | [AccountId.java](相関IDによる汎用追跡/AccountId.java) | 支払いを依頼した口座の識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountId.java) |
| 9 | [PaymentMethod.java](相関IDによる汎用追跡/PaymentMethod.java) | カード決済と銀行振込を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentMethod.java) |
| 10 | [PaymentProcessTracker.java](相関IDによる汎用追跡/PaymentProcessTracker.java) | 相関 ID ごとに最新状態とイベント履歴を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_09/PaymentProcessTracker.java) |
| 11 | [TrackedEvent.java](相関IDによる汎用追跡/TrackedEvent.java) | 履歴にイベントの型、識別子、発生時刻を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_09/TrackedEvent.java) |
| 12 | [PaymentProcessTrackerRepository.java](相関IDによる汎用追跡/PaymentProcessTrackerRepository.java) | 相関 ID で追跡行を取得・保存します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_09/PaymentProcessTrackerRepository.java) |

関連するテスト・設定の原典

- [相関 ID の有無と追跡行を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_10/GenericTrackingProjectionTest.java)

## 保存済みイベントの照会

集約が相関 ID を付けて保存したイベントを、集約 ID で直接読む方法と、全体のストリームを相関 ID で絞る方法で照会します。開始コマンドの送り手と照会の呼び出し元は結合テストです。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [PaymentProcessEventStoreQuery.java](保存済みイベントの照会/PaymentProcessEventStoreQuery.java) | 集約のイベント列を直接読み、または全体のストリームを相関 ID で絞ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_13/PaymentProcessEventStoreQuery.java) |
| 2 | [StartPaymentCommand.java](保存済みイベントの照会/StartPaymentCommand.java) | 支払いの開始を集約へ依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/StartPaymentCommand.java) |
| 3 | [PaymentProcessAggregateAdapter.java](保存済みイベントの照会/PaymentProcessAggregateAdapter.java) | 受付イベントを発行し、保存時に相関 ID を付けます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_06/PaymentProcessAggregateAdapter.java) |
| 4 | [PaymentProcessAcceptedEvent.java](保存済みイベントの照会/PaymentProcessAcceptedEvent.java) | 支払いを受け付けた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessAcceptedEvent.java) |
| 5 | [PaymentProcessEvent.java](保存済みイベントの照会/PaymentProcessEvent.java) | 支払いイベントが共通で持つ支払い ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessEvent.java) |
| 6 | [PaymentProcessId.java](保存済みイベントの照会/PaymentProcessId.java) | 同じ支払いを指す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentProcessId.java) |
| 7 | [AccountId.java](保存済みイベントの照会/AccountId.java) | 支払いを依頼した口座の識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountId.java) |
| 8 | [PaymentMethod.java](保存済みイベントの照会/PaymentMethod.java) | カード決済と銀行振込を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentMethod.java) |

関連するテスト・設定の原典

- [受付イベントを出す集約と照会をつなぐ起動構成](../src/test/java/org/example/cqrsesbooksamples/chapter07/_13/Chapter07_13TestApplication.java)
- [二通りの読み出しを検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_13/EventStoreQueryIntegrationTest.java)
- [シリアライザ設定](../src/main/resources/application.properties)

## サーガによる支払いの進行

サーガの部分例です。受付から進み、承認後は完了と通知をつなぎ、拒否時は取消を依頼して終了します。受付イベントの発行元は章内にありますが、サーガと接続する起動構成はありません。後続コマンドの受け手、承認・拒否・完了・通知済みの発行元、振込の依頼後にサーガを進めるハンドラは原典にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [PaymentProcessSaga.java](サーガによる支払いの進行/PaymentProcessSaga.java) | 支払い ID で進行を引き、決済・完了・通知・取消の依頼を振り分けます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_14/PaymentProcessSaga.java) |
| 2 | [PaymentProcessAcceptedEvent.java](サーガによる支払いの進行/PaymentProcessAcceptedEvent.java) | 支払いを受け付けた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessAcceptedEvent.java) |
| 3 | [CreditAcceptedEvent.java](サーガによる支払いの進行/CreditAcceptedEvent.java) | カード決済が承認された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/CreditAcceptedEvent.java) |
| 4 | [PaymentProcessCompletedEvent.java](サーガによる支払いの進行/PaymentProcessCompletedEvent.java) | 支払いが完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessCompletedEvent.java) |
| 5 | [CreditRejectedEvent.java](サーガによる支払いの進行/CreditRejectedEvent.java) | カード決済が拒否された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/CreditRejectedEvent.java) |
| 6 | [NotificationPaymentExecutionSentEvent.java](サーガによる支払いの進行/NotificationPaymentExecutionSentEvent.java) | 支払い完了の通知が送られた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/NotificationPaymentExecutionSentEvent.java) |
| 7 | [ExecuteCreditPaymentCommand.java](サーガによる支払いの進行/ExecuteCreditPaymentCommand.java) | カード決済の実行を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/ExecuteCreditPaymentCommand.java) |
| 8 | [RequestBankTransferCommand.java](サーガによる支払いの進行/RequestBankTransferCommand.java) | 銀行振込の手配を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/RequestBankTransferCommand.java) |
| 9 | [CompletePaymentProcessCommand.java](サーガによる支払いの進行/CompletePaymentProcessCommand.java) | 支払いの完了を集約へ依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/CompletePaymentProcessCommand.java) |
| 10 | [SendPaymentCompletionNotificationCommand.java](サーガによる支払いの進行/SendPaymentCompletionNotificationCommand.java) | 支払い完了の通知を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/SendPaymentCompletionNotificationCommand.java) |
| 11 | [CancelPaymentProcessCommand.java](サーガによる支払いの進行/CancelPaymentProcessCommand.java) | 拒否の理由を添えて支払いの取消を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/CancelPaymentProcessCommand.java) |
| 12 | [PaymentProcessEvent.java](サーガによる支払いの進行/PaymentProcessEvent.java) | 支払いイベントが共通で持つ支払い ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessEvent.java) |
| 13 | [PaymentProcessId.java](サーガによる支払いの進行/PaymentProcessId.java) | 同じ支払いを指す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentProcessId.java) |
| 14 | [AccountId.java](サーガによる支払いの進行/AccountId.java) | 支払いを依頼した口座の識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountId.java) |
| 15 | [PaymentMethod.java](サーガによる支払いの進行/PaymentMethod.java) | カード決済と銀行振込を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentMethod.java) |

関連するテスト・設定の原典

- [イベントごとのコマンド送信とサーガの終了を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_14/PaymentProcessSagaTest.java)

## 担当ごとの支払いポリシー

担当別ハンドラの部分例です。受付イベントを発行する集約は章内にありますが、この例と接続する構成はありません。カード承認と支払い完了の発行元、および後続コマンドの受け手は原典にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [CreditPaymentHandler.java](担当ごとの支払いポリシー/CreditPaymentHandler.java) | カードの受付で決済を依頼し、承認を受けて支払いの完了を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_15/CreditPaymentHandler.java) |
| 2 | [BankTransferHandler.java](担当ごとの支払いポリシー/BankTransferHandler.java) | 振込の受付を受け、振込の手配を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_15/BankTransferHandler.java) |
| 3 | [PaymentNotificationHandler.java](担当ごとの支払いポリシー/PaymentNotificationHandler.java) | 支払いの完了を受け、通知を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_15/PaymentNotificationHandler.java) |
| 4 | [PaymentProcessAcceptedEvent.java](担当ごとの支払いポリシー/PaymentProcessAcceptedEvent.java) | 支払いを受け付けた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessAcceptedEvent.java) |
| 5 | [CreditAcceptedEvent.java](担当ごとの支払いポリシー/CreditAcceptedEvent.java) | カード決済が承認された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/CreditAcceptedEvent.java) |
| 6 | [PaymentProcessCompletedEvent.java](担当ごとの支払いポリシー/PaymentProcessCompletedEvent.java) | 支払いが完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessCompletedEvent.java) |
| 7 | [ExecuteCreditPaymentCommand.java](担当ごとの支払いポリシー/ExecuteCreditPaymentCommand.java) | カード決済の実行を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/ExecuteCreditPaymentCommand.java) |
| 8 | [RequestBankTransferCommand.java](担当ごとの支払いポリシー/RequestBankTransferCommand.java) | 銀行振込の手配を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/RequestBankTransferCommand.java) |
| 9 | [CompletePaymentProcessCommand.java](担当ごとの支払いポリシー/CompletePaymentProcessCommand.java) | 支払いの完了を集約へ依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/CompletePaymentProcessCommand.java) |
| 10 | [SendPaymentCompletionNotificationCommand.java](担当ごとの支払いポリシー/SendPaymentCompletionNotificationCommand.java) | 支払い完了の通知を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/SendPaymentCompletionNotificationCommand.java) |
| 11 | [PaymentProcessEvent.java](担当ごとの支払いポリシー/PaymentProcessEvent.java) | 支払いイベントが共通で持つ支払い ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessEvent.java) |
| 12 | [PaymentProcessId.java](担当ごとの支払いポリシー/PaymentProcessId.java) | 同じ支払いを指す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentProcessId.java) |
| 13 | [AccountId.java](担当ごとの支払いポリシー/AccountId.java) | 支払いを依頼した口座の識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountId.java) |
| 14 | [PaymentMethod.java](担当ごとの支払いポリシー/PaymentMethod.java) | カード決済と銀行振込を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentMethod.java) |

関連するテスト・設定の原典

- [担当ごとのコマンド送信を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_15/ChoreographyHandlersTest.java)

## 支払いの途中経過を照会

投影と照会をつなぐ例です。結合テストが受付・カード承認・完了を発行し、状態の変化を照会します。この構成でイベントを発行する業務側のコードはありません。照会コントローラの「削除済み（旧 7.3）」は旧紙面への注記で、結合テストではこのクラスを使います。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [PaymentProcessStatusProjection.java](支払いの途中経過を照会/PaymentProcessStatusProjection.java) | ペイロードの支払い ID で照会行の現在状態を更新します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatusProjection.java) |
| 2 | [PaymentProcessAcceptedEvent.java](支払いの途中経過を照会/PaymentProcessAcceptedEvent.java) | 支払いを受け付けた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessAcceptedEvent.java) |
| 3 | [CreditAcceptedEvent.java](支払いの途中経過を照会/CreditAcceptedEvent.java) | カード決済が承認された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/CreditAcceptedEvent.java) |
| 4 | [PaymentProcessCompletedEvent.java](支払いの途中経過を照会/PaymentProcessCompletedEvent.java) | 支払いが完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessCompletedEvent.java) |
| 5 | [BankTransferRequestedEvent.java](支払いの途中経過を照会/BankTransferRequestedEvent.java) | 振込が依頼された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/BankTransferRequestedEvent.java) |
| 6 | [PaymentProcessEvent.java](支払いの途中経過を照会/PaymentProcessEvent.java) | 支払いイベントが共通で持つ支払い ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessEvent.java) |
| 7 | [PaymentProcessId.java](支払いの途中経過を照会/PaymentProcessId.java) | 同じ支払いを指す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentProcessId.java) |
| 8 | [AccountId.java](支払いの途中経過を照会/AccountId.java) | 支払いを依頼した口座の識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/AccountId.java) |
| 9 | [PaymentMethod.java](支払いの途中経過を照会/PaymentMethod.java) | カード決済と銀行振込を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/PaymentMethod.java) |
| 10 | [PaymentProcessStatus.java](支払いの途中経過を照会/PaymentProcessStatus.java) | 照会用に支払いの現在状態と更新時刻を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatus.java) |
| 11 | [PaymentProcessState.java](支払いの途中経過を照会/PaymentProcessState.java) | 受付・カード承認・振込依頼・完了の状態を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessState.java) |
| 12 | [PaymentProcessStatusRepository.java](支払いの途中経過を照会/PaymentProcessStatusRepository.java) | 支払い ID で状態を取得・保存します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatusRepository.java) |
| 13 | [PaymentProcessStatusController.java](支払いの途中経過を照会/PaymentProcessStatusController.java) | 支払い ID で状態を照会し、行がなければエラーにします。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatusController.java) |
| 14 | [PaymentProcessStatusResponse.java](支払いの途中経過を照会/PaymentProcessStatusResponse.java) | 支払いの状態と最終更新時刻を HTTP で返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_01/PaymentProcessStatusResponse.java) |
| 15 | [NotFoundException.java](支払いの途中経過を照会/NotFoundException.java) | 照会対象の支払いが存在しないことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/support/NotFoundException.java) |
| 16 | [PooledProcessorDefaultConfig.java](支払いの途中経過を照会/PooledProcessorDefaultConfig.java) | ストリーミング型の既定と例外伝播を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/PooledProcessorDefaultConfig.java) |

関連するテスト・設定の原典

- [投影と照会を取り込む起動構成](../src/test/java/org/example/cqrsesbooksamples/chapter07/_01/Chapter07_01TestApplication.java)
- [受付から完了までの状態と、存在しない ID の応答を検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_01/PayloadTrackingIntegrationTest.java)
- [既定のプロセッサを取り込む設定](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [シリアライザ設定](../src/main/resources/application.properties)

## 注文から支払いを起動する契約

三つの独立した契約例です。注文イベントの例では決済が注文側の型を参照します。HTTP の例では決済が受付の入出力を定義します。Kafka の例では注文が支払い依頼を送り、決済が同じトピックで受け取ります。注文イベントの発行元と HTTP 受付の呼び出し元は各例の原典にありません。三例とも実際の決済実行はコメントで、Kafka には決済結果を返す経路もありません。注文イベントの受け手の「削除済み（旧 7.18）」は旧紙面への注記です。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [PaymentEventHandler.java](注文から支払いを起動する契約/PaymentEventHandler.java) | 注文作成の事実を決済側で直接受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_18/PaymentEventHandler.java) |
| 2 | [OrderCreatedEvent.java](注文から支払いを起動する契約/OrderCreatedEvent.java) | 注文側が定義する注文作成の事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_16/OrderCreatedEvent.java) |
| 3 | [OrderType.java](注文から支払いを起動する契約/OrderType.java) | 注文側の通常注文と定期契約の注文を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_16/OrderType.java) |
| 4 | [PaymentController.java](注文から支払いを起動する契約/PaymentController.java) | 決済側で支払い依頼を受け付け、受付結果を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_19/PaymentController.java) |
| 5 | [PaymentRequest.java](注文から支払いを起動する契約/PaymentRequest.java) | 決済 HTTP API が受け取る注文 ID・金額・決済方式を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_19/PaymentRequest.java) |
| 6 | [PaymentResponse.java](注文から支払いを起動する契約/PaymentResponse.java) | 決済 HTTP API が返す支払い ID と受付状態を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_19/PaymentResponse.java) |
| 7 | [OrderService.java](注文から支払いを起動する契約/OrderService.java) | 注文から支払い依頼を作り、Kafka のトピックへ送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_20/OrderService.java) |
| 8 | [Order.java](注文から支払いを起動する契約/Order.java) | 支払い依頼の元となる注文 ID と金額を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_20/Order.java) |
| 9 | [PaymentRequestMessage.java](注文から支払いを起動する契約/PaymentRequestMessage.java) | Kafka で送る支払い依頼の注文 ID と金額を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_20/PaymentRequestMessage.java) |
| 10 | [PaymentMessageListener.java](注文から支払いを起動する契約/PaymentMessageListener.java) | 同じトピックで決済側が支払い依頼を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter07/_20/PaymentMessageListener.java) |

関連するテスト・設定の原典

- [注文作成イベントを受け取るテスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_18/PaymentEventHandlerTest.java)
- [決済 HTTP API の受付契約を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_19/PaymentControllerTest.java)
- [Kafka で支払い依頼の送信から受信までを検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter07/_20/MessageBrokerContractIntegrationTest.java)

## 番号ごとの掲載範囲

| 番号 | 掲載範囲と理由 |
| --- | --- |
| `_01` | 採用。ペイロードの支払い ID で途中経過を投影・照会する例と、ほかの例で共通のイベント型です。 |
| `_04` | テストのみ。受付から追跡投影までをつなぐ構成を参照できます。 |
| `_05` | 採用。受付で相関 ID を付けます。 |
| `_06` | 採用。照会の例で、保存するイベントに相関 ID を付けます。 |
| `_07` | 採用。受付から受け取ったメタデータを引き継ぎます。 |
| `_08` | 採用。業務の相関 ID とメッセージの起点を伝搬します。 |
| `_09` | 採用。イベント別の投影と、汎用追跡にも共通する保存先です。 |
| `_10` | 採用。相関 ID を持つイベントを汎用ハンドラで記録します。 |
| `_11` | 未掲載。メタデータを受け取る部分例です。 |
| `_12` | 未掲載。受付から状態文字列を作る部分例です。 |
| `_13` | 採用。保存済みイベントを集約 ID と相関 ID で読みます。 |
| `_14` | 採用。サーガが支払いの進行を持つ例です。 |
| `_15` | 採用。担当ごとのハンドラが次の依頼を出す例です。 |
| `_16` | 一部採用。注文イベントの購読例が参照する注文作成と注文種別を収録します。取消や注文種別ごとの分岐を決済側に持つ比較用ハンドラは省きます。 |
| `_17` | 未掲載。注文側で決済用の依頼を組み立てる例です。クライアント実装や決済 HTTP API との接続は原典にないため、同期契約は入出力が読める決済側の HTTP API を代表にします。 |
| `_18` | 採用。注文のイベント型を直接参照する受け手です。旧紙面からの「削除済み」注記があります。 |
| `_19` | 採用。決済側が持つ HTTP の受付契約です。 |
| `_20` | 採用。注文側の依頼送信と決済側の受信を結合テストで照合できます。 |

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` の側です。
