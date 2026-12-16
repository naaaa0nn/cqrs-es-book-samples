# 第6章の Java の完成形

第6章は5つのテーマから選べます。迷ったら「支払いの受付と結果照会」から読んでください。

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` 側です。

| テーマ | 答える問い | 最初に読むファイル | 選んだ理由と違い |
| --- | --- | --- | --- |
| [支払いの受付と結果照会](支払いの受付と結果照会/) | 支払いを受け付けてから確定結果を返すまで、何を待ちますか。 | [PaymentsController.java](支払いの受付と結果照会/PaymentsController.java) | 基本の決済フローに、結果を購読・ポーリングする入口をつなぐ例です。両方の照会を結合テストで追えます。 |
| [呼び出し中のカード決済再試行](呼び出し中のカード決済再試行/) | 一度の決済コマンドの中で、どの応答を再試行しますか。 | [CreditService.java](呼び出し中のカード決済再試行/CreditService.java) | 講義で扱う再試行付きサービスの独立した例です。業務上の拒否と API 呼び出しの失敗を分けて確認できます。 |
| [失敗イベントからの再試行予約](失敗イベントからの再試行予約/) | 呼び出しの失敗を受けた後、次の決済コマンドをいつ送りますか。 | [CreditRetrySchedulingHandler.java](失敗イベントからの再試行予約/CreditRetrySchedulingHandler.java) | 予約・再送を扱う部分例です。待ち時間と打ち切りが、外部 API を呼ぶサービスから独立しています。 |
| [イベントで作るやること項目](イベントで作るやること項目/) | リストに項目を追加した事実から、どう項目集約を作りますか。 | [TodoListAggregate.java](イベントで作るやること項目/TodoListAggregate.java) | 追加・締めの制約と、イベントを受けた別の処理で項目を作る経路を読めます。 |
| [リストと初期項目の一括登録](リストと初期項目の一括登録/) | リストと初期項目の作成を同じ作業単位に収めるにはどうしますか。 | [TodoListAggregate.java](リストと初期項目の一括登録/TodoListAggregate.java) | 登録時に項目集約も直接作る独立した例です。イベントで後から項目を作る例と作業単位が異なります。 |

## 支払いの受付と結果照会

`_01` の基本フローを `_24` の二つの照会入口から呼べます。入口が共有する開始コマンドと、投影が購読するイベントは、結合テストの設定でもつながっています。 [投影の import](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentStatusProjection.java#L10-L12)・[結合テストの構成](../src/test/java/org/example/cqrsesbooksamples/chapter06/SyncPaymentTestApplication.java)・[購読クエリで結果を待つ](../src/test/java/org/example/cqrsesbooksamples/chapter06/SyncPaymentIntegrationTest.java)・[ポーリングで結果を待つ](../src/test/java/org/example/cqrsesbooksamples/chapter06/PollingPaymentIntegrationTest.java)
結合テストは外部 API のスタブと口座データを用意し、着金イベントも発行します。本番側に着金の検出・照合や実際の外部通知処理はありません。振込依頼の受付・失敗、カード API の呼び出し失敗、通知済みのイベントを購読する処理も、この組み合わせにはありません。
`RequestBankTransferCommand`、`BankTransferService`、`PaymentProcessNotificationHandler` の「削除済み」は旧紙面の掲載箇所に対する注記です。原典に残る振込依頼と完了通知の経路を読むために載せています。
[受付と着金後の完了](../src/test/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentFlowIntegrationTest.java)・[通知結果](../src/test/java/org/example/cqrsesbooksamples/chapter06/_01/NotificationServiceIntegrationTest.java)・[イベントプロセッサの登録](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)・[アプリケーション設定](../src/main/resources/application.properties)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [PaymentsController.java](支払いの受付と結果照会/PaymentsController.java) | 口座を照会してから開始コマンドを送り、受付 ID を返す HTTP の入口です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentsController.java) |
| 2 | [PaymentsPostRequest.java](支払いの受付と結果照会/PaymentsPostRequest.java) | 受付に必要な口座・金額・決済手段を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentsPostRequest.java) |
| 3 | [GetAccountQuery.java](支払いの受付と結果照会/GetAccountQuery.java) | 受付前に口座の有無を照会します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/GetAccountQuery.java) |
| 4 | [AccountQueryHandler.java](支払いの受付と結果照会/AccountQueryHandler.java) | 口座の読み取りモデルを模したメモリ上の照会先です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/AccountQueryHandler.java) |
| 5 | [AccountData.java](支払いの受付と結果照会/AccountData.java) | 照会時に渡す口座情報を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/AccountData.java) |
| 6 | [GetAccountQueryResult.java](支払いの受付と結果照会/GetAccountQueryResult.java) | 口座の有無を結果として返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/GetAccountQueryResult.java) |
| 7 | [NotFoundException.java](支払いの受付と結果照会/NotFoundException.java) | 受付前に照会した口座が見つからないことを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/NotFoundException.java) |
| 8 | [StartPaymentCommand.java](支払いの受付と結果照会/StartPaymentCommand.java) | 支払い集約の作成と決済の開始を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/StartPaymentCommand.java) |
| 9 | [PaymentProcessAggregateAdapter.java](支払いの受付と結果照会/PaymentProcessAggregateAdapter.java) | 開始・完了コマンドを受け、支払いのイベントを適用します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessAggregateAdapter.java) |
| 10 | [PaymentProcess.java](支払いの受付と結果照会/PaymentProcess.java) | 金額と現在状態を確認し、受付・完了の事実から状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcess.java) |
| 11 | [PaymentProcessAcceptedEvent.java](支払いの受付と結果照会/PaymentProcessAcceptedEvent.java) | 支払いの受付と決済手段を後続ハンドラへ伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessAcceptedEvent.java) |
| 12 | [PaymentProcessEvent.java](支払いの受付と結果照会/PaymentProcessEvent.java) | 支払い集約を復元するイベントの共通型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessEvent.java) |
| 13 | [PaymentProcessStatus.java](支払いの受付と結果照会/PaymentProcessStatus.java) | 支払い集約の進行状態を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessStatus.java) |
| 14 | [PaymentMethod.java](支払いの受付と結果照会/PaymentMethod.java) | 受付後にカードと銀行振込の処理を振り分ける値です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentMethod.java) |
| 15 | [PaymentsPostResponse.java](支払いの受付と結果照会/PaymentsPostResponse.java) | 受け付けた支払いの識別子を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentsPostResponse.java) |
| 16 | [PaymentProcessCreditPaymentHandler.java](支払いの受付と結果照会/PaymentProcessCreditPaymentHandler.java) | カード支払いの受付イベントから決済コマンドを送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCreditPaymentHandler.java) |
| 17 | [CreditService.java](支払いの受付と結果照会/CreditService.java) | 外部 API に依頼し、呼び出し失敗・カード承認・拒否をイベントで伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditService.java) |
| 18 | [ExecuteCreditPaymentCommand.java](支払いの受付と結果照会/ExecuteCreditPaymentCommand.java) | 支払い ID、口座、金額、再試行回数を携えてカード決済を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/ExecuteCreditPaymentCommand.java) |
| 19 | [CreditApi.java](支払いの受付と結果照会/CreditApi.java) | カード決済の外部 API の契約です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditApi.java) |
| 20 | [CreditMakePaymentRequest.java](支払いの受付と結果照会/CreditMakePaymentRequest.java) | 外部 API に支払い ID、口座、金額を渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentRequest.java) |
| 21 | [CreditMakePaymentResponse.java](支払いの受付と結果照会/CreditMakePaymentResponse.java) | HTTP の応答と業務上の承認結果を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentResponse.java) |
| 22 | [CreditAcceptedEvent.java](支払いの受付と結果照会/CreditAcceptedEvent.java) | カード会社が支払いを承認したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditAcceptedEvent.java) |
| 23 | [CreditRejectedEvent.java](支払いの受付と結果照会/CreditRejectedEvent.java) | カード会社が支払いを拒否したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditRejectedEvent.java) |
| 24 | [CreditMakePaymentFailedEvent.java](支払いの受付と結果照会/CreditMakePaymentFailedEvent.java) | 呼び出し失敗の理由と元のコマンドを引き継ぎます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentFailedEvent.java) |
| 25 | [PaymentProcessId.java](支払いの受付と結果照会/PaymentProcessId.java) | 試行が同じ支払いに属することを示す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessId.java) |
| 26 | [AccountId.java](支払いの受付と結果照会/AccountId.java) | 決済対象の口座を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/AccountId.java) |
| 27 | [PaymentProcessCompleteHandler.java](支払いの受付と結果照会/PaymentProcessCompleteHandler.java) | カード承認イベントを受け、支払いの完了を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCompleteHandler.java) |
| 28 | [PaymentProcessStartBankTransferHandler.java](支払いの受付と結果照会/PaymentProcessStartBankTransferHandler.java) | 銀行振込の受付イベントから振込依頼コマンドを送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessStartBankTransferHandler.java) |
| 29 | [RequestBankTransferCommand.java](支払いの受付と結果照会/RequestBankTransferCommand.java) | 口座と金額を指定して振込受付を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/RequestBankTransferCommand.java) |
| 30 | [BankTransferService.java](支払いの受付と結果照会/BankTransferService.java) | 銀行 API に振込を依頼し、受付または呼び出し失敗を発行します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferService.java) |
| 31 | [BankTransferApi.java](支払いの受付と結果照会/BankTransferApi.java) | 振込受付を依頼する外部 API の契約です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferApi.java) |
| 32 | [BankTransferRequest.java](支払いの受付と結果照会/BankTransferRequest.java) | 銀行 API に口座と金額を渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferRequest.java) |
| 33 | [BankTransferResponse.java](支払いの受付と結果照会/BankTransferResponse.java) | 銀行の振込受付番号を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferResponse.java) |
| 34 | [BankApiException.java](支払いの受付と結果照会/BankApiException.java) | 銀行 API の呼び出し失敗を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankApiException.java) |
| 35 | [BankTransferRequestedEvent.java](支払いの受付と結果照会/BankTransferRequestedEvent.java) | 振込依頼が受け付けられたことと受付番号を伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferRequestedEvent.java) |
| 36 | [BankTransferRequestFailedEvent.java](支払いの受付と結果照会/BankTransferRequestFailedEvent.java) | 振込を依頼できなかったことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferRequestFailedEvent.java) |
| 37 | [BankTransferDetectedEvent.java](支払いの受付と結果照会/BankTransferDetectedEvent.java) | 着金が検出されたことを支払い ID で伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferDetectedEvent.java) |
| 38 | [BankTransferCompleteHandler.java](支払いの受付と結果照会/BankTransferCompleteHandler.java) | 着金イベントを受け、支払いの完了を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/BankTransferCompleteHandler.java) |
| 39 | [CompletePaymentProcessCommand.java](支払いの受付と結果照会/CompletePaymentProcessCommand.java) | 支払い集約に完了の記録を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CompletePaymentProcessCommand.java) |
| 40 | [PaymentProcessCompletedEvent.java](支払いの受付と結果照会/PaymentProcessCompletedEvent.java) | 支払いが完了したことを通知と投影へ伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCompletedEvent.java) |
| 41 | [PaymentProcessNotificationHandler.java](支払いの受付と結果照会/PaymentProcessNotificationHandler.java) | 支払い完了の事実から通知コマンドを送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessNotificationHandler.java) |
| 42 | [SendPaymentCompletionNotificationCommand.java](支払いの受付と結果照会/SendPaymentCompletionNotificationCommand.java) | 支払いの完了を通知するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/SendPaymentCompletionNotificationCommand.java) |
| 43 | [NotificationService.java](支払いの受付と結果照会/NotificationService.java) | 通知依頼を受け、支払い集約から口座 ID を取得して通知済みイベントを発行します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/NotificationService.java) |
| 44 | [PaymentCompletionNotifiedEvent.java](支払いの受付と結果照会/PaymentCompletionNotifiedEvent.java) | 通知処理の結果を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentCompletionNotifiedEvent.java) |
| 45 | [PaymentController.java](支払いの受付と結果照会/PaymentController.java) | 開始コマンドの前に購読クエリを用意し、終端の更新を待ちます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentController.java) |
| 46 | [PaymentPollingController.java](支払いの受付と結果照会/PaymentPollingController.java) | 開始コマンドを一度送り、終端状態になるまで照会を繰り返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentPollingController.java) |
| 47 | [PaymentRequest.java](支払いの受付と結果照会/PaymentRequest.java) | 結果まで待つ HTTP の入口で口座・金額・決済手段を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentRequest.java) |
| 48 | [PaymentStatusQuery.java](支払いの受付と結果照会/PaymentStatusQuery.java) | 支払い ID で利用者向けの結果を照会します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentStatusQuery.java) |
| 49 | [PaymentStatusProjection.java](支払いの受付と結果照会/PaymentStatusProjection.java) | 受付・完了・カード拒否を購読し、結果の照会と更新配信に応えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentStatusProjection.java) |
| 50 | [PaymentStatus.java](支払いの受付と結果照会/PaymentStatus.java) | 照会で見える処理中・完了・失敗を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentStatus.java) |
| 51 | [PaymentResult.java](支払いの受付と結果照会/PaymentResult.java) | 支払い ID と終端状態を HTTP で返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_24/PaymentResult.java) |
| 52 | [PooledProcessorDefaultConfig.java](支払いの受付と結果照会/PooledProcessorDefaultConfig.java) | 投影などを処理するストリーミングイベントプロセッサの既定を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/PooledProcessorDefaultConfig.java) |

## 呼び出し中のカード決済再試行

コマンドハンドラの独立した例です。送出元は基本フローのカード開始ハンドラにあります。このサービス単体のテストはコマンドを直接渡して発行イベントを確かめます。外部 API 側で重複請求を防ぐ契約はこの例にありません。
[基本フローのカード開始ハンドラ](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessCreditPaymentHandler.java)・[共有する型の import](../src/main/java/org/example/cqrsesbooksamples/chapter06/_09/CreditService.java#L8-L14)・[再試行と発行イベントのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter06/_09/RetryingCreditServiceTest.java)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [CreditService.java](呼び出し中のカード決済再試行/CreditService.java) | 同じ支払い ID のまま外部 API を最大三回試行し、最終結果をイベントにします。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_09/CreditService.java) |
| 2 | [ExecuteCreditPaymentCommand.java](呼び出し中のカード決済再試行/ExecuteCreditPaymentCommand.java) | 支払い ID、口座、金額、再試行回数を携えてカード決済を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/ExecuteCreditPaymentCommand.java) |
| 3 | [CreditApi.java](呼び出し中のカード決済再試行/CreditApi.java) | カード決済の外部 API の契約です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditApi.java) |
| 4 | [CreditMakePaymentRequest.java](呼び出し中のカード決済再試行/CreditMakePaymentRequest.java) | 外部 API に支払い ID、口座、金額を渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentRequest.java) |
| 5 | [CreditMakePaymentResponse.java](呼び出し中のカード決済再試行/CreditMakePaymentResponse.java) | HTTP の応答と業務上の承認結果を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentResponse.java) |
| 6 | [CreditAcceptedEvent.java](呼び出し中のカード決済再試行/CreditAcceptedEvent.java) | カード会社が支払いを承認したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditAcceptedEvent.java) |
| 7 | [CreditRejectedEvent.java](呼び出し中のカード決済再試行/CreditRejectedEvent.java) | カード会社が支払いを拒否したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditRejectedEvent.java) |
| 8 | [CreditMakePaymentFailedEvent.java](呼び出し中のカード決済再試行/CreditMakePaymentFailedEvent.java) | 呼び出し失敗の理由と元のコマンドを引き継ぎます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentFailedEvent.java) |
| 9 | [PaymentProcessId.java](呼び出し中のカード決済再試行/PaymentProcessId.java) | 試行が同じ支払いに属することを示す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessId.java) |
| 10 | [AccountId.java](呼び出し中のカード決済再試行/AccountId.java) | 決済対象の口座を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/AccountId.java) |

## 失敗イベントからの再試行予約

予約と再送の部分例です。基本のカード決済サービスは非 200 応答の失敗イベントの発行元と再送コマンドの受け手として読めます。原典のテストは予約と再送を個別に確かめます。予約ハンドラを動かす Bean 登録、打ち切りイベントの購読先、および再試行と決済を通した結合テストはありません。
`CreditRetryExecutionHandler` の「削除済み」は旧紙面の掲載箇所を指します。原典に残る予約済みイベントからコマンドを送る処理を載せています。
[失敗イベントの import](../src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetrySchedulingHandler.java#L10)・[再送コマンドの import](../src/main/java/org/example/cqrsesbooksamples/chapter06/_10/ExternalRetryRequestedEvent.java#L3)・[予約と打ち切りのテスト](../src/test/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetrySchedulingHandlerTest.java)・[コマンド再送のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetryExecutionHandlerTest.java)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [CreditRetrySchedulingHandler.java](失敗イベントからの再試行予約/CreditRetrySchedulingHandler.java) | 呼び出し失敗を受け、次の試行を予約するか打ち切るか判断します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetrySchedulingHandler.java) |
| 2 | [CreditService.java](失敗イベントからの再試行予約/CreditService.java) | 基本例で失敗イベントを発行し、再送された決済コマンドの型を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditService.java) |
| 3 | [ExternalRetryRequestedEvent.java](失敗イベントからの再試行予約/ExternalRetryRequestedEvent.java) | 指定時刻に再送するコマンドを保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_10/ExternalRetryRequestedEvent.java) |
| 4 | [CreditRetryExecutionHandler.java](失敗イベントからの再試行予約/CreditRetryExecutionHandler.java) | 予約したイベントを受け、決済コマンドを再送します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditRetryExecutionHandler.java) |
| 5 | [CreditMakePaymentCriticalErrorOccurredEvent.java](失敗イベントからの再試行予約/CreditMakePaymentCriticalErrorOccurredEvent.java) | 再試行の上限に達したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_10/CreditMakePaymentCriticalErrorOccurredEvent.java) |
| 6 | [ExecuteCreditPaymentCommand.java](失敗イベントからの再試行予約/ExecuteCreditPaymentCommand.java) | 支払い ID、口座、金額、再試行回数を携えてカード決済を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/ExecuteCreditPaymentCommand.java) |
| 7 | [CreditApi.java](失敗イベントからの再試行予約/CreditApi.java) | カード決済の外部 API の契約です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditApi.java) |
| 8 | [CreditMakePaymentRequest.java](失敗イベントからの再試行予約/CreditMakePaymentRequest.java) | 外部 API に支払い ID、口座、金額を渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentRequest.java) |
| 9 | [CreditMakePaymentResponse.java](失敗イベントからの再試行予約/CreditMakePaymentResponse.java) | HTTP の応答と業務上の承認結果を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentResponse.java) |
| 10 | [CreditAcceptedEvent.java](失敗イベントからの再試行予約/CreditAcceptedEvent.java) | カード会社が支払いを承認したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditAcceptedEvent.java) |
| 11 | [CreditRejectedEvent.java](失敗イベントからの再試行予約/CreditRejectedEvent.java) | カード会社が支払いを拒否したことを伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditRejectedEvent.java) |
| 12 | [CreditMakePaymentFailedEvent.java](失敗イベントからの再試行予約/CreditMakePaymentFailedEvent.java) | 呼び出し失敗の理由と元のコマンドを引き継ぎます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/CreditMakePaymentFailedEvent.java) |
| 13 | [PaymentProcessId.java](失敗イベントからの再試行予約/PaymentProcessId.java) | 試行が同じ支払いに属することを示す識別子です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/PaymentProcessId.java) |
| 14 | [AccountId.java](失敗イベントからの再試行予約/AccountId.java) | 決済対象の口座を識別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_01/AccountId.java) |

## イベントで作るやること項目

リストの登録・追加・締めを送る本番用の入口は原典にありません。登録・追加と締めた後の拒否、追加イベントを購読する処理、項目集約の作成は個別のテストで確かめられます。
集約内の「削除済み」は旧紙面の掲載箇所に対する注記です。登録と追加の判断から、追加イベントの反映まで原典の全文を載せています。
[リストの登録・追加・拒否](../src/test/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListAggregateTest.java)・[イベントから作成コマンドへ](../src/test/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemMaterializationHandlerTest.java)・[項目集約の作成](../src/test/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemAggregateTest.java)・[イベントプロセッサの登録](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)・[アプリケーション設定](../src/main/resources/application.properties)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [TodoListAggregate.java](イベントで作るやること項目/TodoListAggregate.java) | リストを登録し、未締めの場合だけ項目追加を受け付けます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListAggregate.java) |
| 2 | [RegisterTodoListCommand.java](イベントで作るやること項目/RegisterTodoListCommand.java) | 初期項目と日付を指定してリストの登録を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/RegisterTodoListCommand.java) |
| 3 | [TodoListCreatedEvent.java](イベントで作るやること項目/TodoListCreatedEvent.java) | リストの登録を記録し、状態と項目 ID の一覧を初期化します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListCreatedEvent.java) |
| 4 | [AddTodoItemCommand.java](イベントで作るやること項目/AddTodoItemCommand.java) | 既存リストに項目の追加を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/AddTodoItemCommand.java) |
| 5 | [TodoListItemAddedEvent.java](イベントで作るやること項目/TodoListItemAddedEvent.java) | リストへ項目を追加した事実を別のハンドラへ伝えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListItemAddedEvent.java) |
| 6 | [TodoItemMaterializationHandler.java](イベントで作るやること項目/TodoItemMaterializationHandler.java) | 追加イベントを受け、項目集約の作成コマンドを送ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemMaterializationHandler.java) |
| 7 | [CreateTodoItemCommand.java](イベントで作るやること項目/CreateTodoItemCommand.java) | リスト ID・項目 ID と内容を指定して項目の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/CreateTodoItemCommand.java) |
| 8 | [TodoItemAggregate.java](イベントで作るやること項目/TodoItemAggregate.java) | 作成コマンドを受け、未作成の項目にだけ作成イベントを適用します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemAggregate.java) |
| 9 | [TodoItemCreatedEvent.java](イベントで作るやること項目/TodoItemCreatedEvent.java) | 項目集約が作られた事実を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoItemCreatedEvent.java) |
| 10 | [CloseTodoListCommand.java](イベントで作るやること項目/CloseTodoListCommand.java) | リストを締めて以降の項目追加を止めるよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/CloseTodoListCommand.java) |
| 11 | [TodoListClosedEvent.java](イベントで作るやること項目/TodoListClosedEvent.java) | リストが締められたことを記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListClosedEvent.java) |
| 12 | [TodoListStatus.java](イベントで作るやること項目/TodoListStatus.java) | 項目を追加できる状態かどうかを表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_30/TodoListStatus.java) |
| 13 | [PooledProcessorDefaultConfig.java](イベントで作るやること項目/PooledProcessorDefaultConfig.java) | 追加イベントを処理するストリーミングイベントプロセッサの既定を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/PooledProcessorDefaultConfig.java) |

## リストと初期項目の一括登録

一括登録の独立した例です。登録コマンドの送出元は原典のテストです。テストはリスト側と項目側のイベントが同じ作業単位で発行されることを確かめます。
[一括登録のテスト](../src/test/java/org/example/cqrsesbooksamples/chapter06/_34/TodoListAggregateTest.java)

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| --- | --- | --- | --- |
| 1 | [TodoListAggregate.java](リストと初期項目の一括登録/TodoListAggregate.java) | リスト登録時に明細を追加し、同じ作業単位で項目集約を直接作ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_34/TodoListAggregate.java) |
| 2 | [RegisterTodoListCommand.java](リストと初期項目の一括登録/RegisterTodoListCommand.java) | 日付と初期項目を指定して一括登録を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_34/RegisterTodoListCommand.java) |
| 3 | [TodoListCreatedEvent.java](リストと初期項目の一括登録/TodoListCreatedEvent.java) | リストが作られた事実を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_34/TodoListCreatedEvent.java) |
| 4 | [TodoListItemAddedEvent.java](リストと初期項目の一括登録/TodoListItemAddedEvent.java) | リストに初期項目が加わった事実を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_34/TodoListItemAddedEvent.java) |
| 5 | [TodoItemAggregate.java](リストと初期項目の一括登録/TodoItemAggregate.java) | リスト側から直接作られ、項目の作成イベントを記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_34/TodoItemAggregate.java) |
| 6 | [TodoItemCreatedEvent.java](リストと初期項目の一括登録/TodoItemCreatedEvent.java) | 項目集約が作られた事実を記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter06/_34/TodoItemCreatedEvent.java) |

## 番号別の参照先

| 番号 | 掲載範囲と理由 |
| --- | --- |
| `_01` | 「支払いの受付と結果照会」に採用。再試行の二つの例でも原典の契約を共有しています。 |
| `_02` | 口座照会と開始コマンドの組み立てを依頼ハンドラに置く旧紙面の比較例です。 |
| `_09` | 「呼び出し中のカード決済再試行」に独立した例として採用。 |
| `_10` | 「失敗イベントからの再試行予約」に部分例として採用。 |
| `_24` | 「支払いの受付と結果照会」に採用。購読クエリとポーリングが同じ投影を使います。 |
| `_26` | 項目の関連付けと作成依頼のイベントを分ける比較例です。[作成依頼の購読](../src/main/java/org/example/cqrsesbooksamples/chapter06/_26/TodoItemCreationHandler.java) |
| `_30` | 「イベントで作るやること項目」に採用。項目追加の事実を作成の起点にします。 |
| `_34` | 「リストと初期項目の一括登録」に独立した例として採用。 |
