# 第9章の Java 完成形

予約と枠の連携や、定員を扱う例が四つあります。迷ったら「予約受付から席の解放まで」を読み、定員を超えて確保した場合に何が起きるかは「定員超過の事後調停」で確認してください。

| テーマ | 答える問い | 最初に読むファイル | 選んだ理由と他のテーマとの違い |
| --- | --- | --- | --- |
| [予約受付から席の解放まで](予約受付から席の解放まで/) | 取消と確保が前後しても、予約を取消済みに保ち、確保した席をどう返しますか。 | [ReservationController.java](予約受付から席の解放まで/ReservationController.java) | 第9講の中心例です。HTTP 受付、予約と枠の判断、サーガ、投影・照会がつながります。 |
| [定員超過の事後調停](定員超過の事後調停/) | 超過が投影に現れた後、どの予約を取り消し、何を手動対応として残しますか。 | [ReservationSlotAggregateAdapter.java](定員超過の事後調停/ReservationSlotAggregateAdapter.java) | 定員超過を許す枠の別モデルと、投影後の調停を結合テストで追えます。 |
| [Redisによる残席カウンタ](Redisによる残席カウンタ/) | 定員から始めた残席を減らし、超過したらどう戻しますか。 | [RedisSlotCapacityService.java](Redisによる残席カウンタ/RedisSlotCapacityService.java) | 集約で定員を判断する通常例と比べ、Redis 側のカウンタの初期化・確保・超過時の復元が読めます。 |
| [サブ枠の作成と振り分け](サブ枠の作成と振り分け/) | 定員を四つに分け、同じ予約を同じサブ枠へ送るには何を使いますか。 | [SubSlotCreationService.java](サブ枠の作成と振り分け/SubSlotCreationService.java) | 定員を持つ枠そのものを四つに分ける独立例です。 |

## 予約受付から席の解放まで

HTTP 入口では申込を受け付けた後、キューから予約集約へ送ります。枠の確保と取消が競合したとき、サーガは予約集約の結果を見て席を返します。却下・完了と定員超過専用の取消コマンドも集約は受け付けますが、このアプリの HTTP 入口には送り手がありません。取消ハンドラと枠イベント型の「削除済み」は旧紙面への注記で、現在のサンプルの処理には使われています。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [ReservationController.java](予約受付から席の解放まで/ReservationController.java) | 申込をキューへ入れて 202 を返し、予約 ID で状態を照会します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationController.java) |
| 2 | [ReservationRequest.java](予約受付から席の解放まで/ReservationRequest.java) | 申込の参加者 ID と枠 ID を受け取ります。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationRequest.java) |
| 3 | [ReservationAcceptedResponse.java](予約受付から席の解放まで/ReservationAcceptedResponse.java) | 申込を追跡する予約 ID を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationAcceptedResponse.java) |
| 4 | [ReservationRequestQueue.java](予約受付から席の解放まで/ReservationRequestQueue.java) | 申込を一件ずつ予約集約へ送り、成功応答後に取り出します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationRequestQueue.java) |
| 5 | [ReservationOperationsController.java](予約受付から席の解放まで/ReservationOperationsController.java) | 枠作成・予約承認・取消をコマンドに変換します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/api/ReservationOperationsController.java) |
| 6 | [ReservationAggregateAdapter.java](予約受付から席の解放まで/ReservationAggregateAdapter.java) | 予約コマンドを受け、状態遷移の結果を返し、事実を発行します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationAggregateAdapter.java) |
| 7 | [Reservation.java](予約受付から席の解放まで/Reservation.java) | 予約の受理・承認・取消・完了を判断し、履歴から予約の状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java) |
| 8 | [RequestReservationCommand.java](予約受付から席の解放まで/RequestReservationCommand.java) | 指定の参加者と枠で予約の申込を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/RequestReservationCommand.java) |
| 9 | [ReservationRequestedEvent.java](予約受付から席の解放まで/ReservationRequestedEvent.java) | 申込が記録され、予約が仮予約になった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRequestedEvent.java) |
| 10 | [SlotClaimSaga.java](予約受付から席の解放まで/SlotClaimSaga.java) | 申込から枠を確保し、結果を予約へ返し、取消が先なら席を解放します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/saga/SlotClaimSaga.java) |
| 11 | [ReservationSlotAggregateAdapter.java](予約受付から席の解放まで/ReservationSlotAggregateAdapter.java) | 枠の作成・確保・解放を受け、枠の事実を発行します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationSlotAggregateAdapter.java) |
| 12 | [ReservationSlot.java](予約受付から席の解放まで/ReservationSlot.java) | 枠の定員と確保者から確保・解放を判断し、イベントで状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReservationSlot.java) |
| 13 | [CreateReservationSlotCommand.java](予約受付から席の解放まで/CreateReservationSlotCommand.java) | 定員と時間帯を指定して枠の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/CreateReservationSlotCommand.java) |
| 14 | [TimeRange.java](予約受付から席の解放まで/TimeRange.java) | 予約を受け付ける時間帯を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/TimeRange.java) |
| 15 | [ReservationSlotCreatedEvent.java](予約受付から席の解放まで/ReservationSlotCreatedEvent.java) | 定員を持つ枠が作られた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationSlotCreatedEvent.java) |
| 16 | [ClaimSlotCommand.java](予約受付から席の解放まで/ClaimSlotCommand.java) | 指定の予約に席を確保するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ClaimSlotCommand.java) |
| 17 | [ClaimSlotResult.java](予約受付から席の解放まで/ClaimSlotResult.java) | 確保コマンドの応答として、処理結果をサーガへ返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ClaimSlotResult.java) |
| 18 | [SlotClaimedEvent.java](予約受付から席の解放まで/SlotClaimedEvent.java) | 指定の予約が席を確保した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimedEvent.java) |
| 19 | [SlotClaimFailedEvent.java](予約受付から席の解放まで/SlotClaimFailedEvent.java) | 指定の予約が席を確保できなかった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimFailedEvent.java) |
| 20 | [ReleaseSlotCommand.java](予約受付から席の解放まで/ReleaseSlotCommand.java) | 指定の予約が確保した席の解放を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReleaseSlotCommand.java) |
| 21 | [ReleaseSlotResult.java](予約受付から席の解放まで/ReleaseSlotResult.java) | 解放コマンドの応答として、処理結果を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReleaseSlotResult.java) |
| 22 | [SlotReleasedEvent.java](予約受付から席の解放まで/SlotReleasedEvent.java) | 指定の予約が確保していた席を解放した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotReleasedEvent.java) |
| 23 | [ReservationSlotEvent.java](予約受付から席の解放まで/ReservationSlotEvent.java) | 各枠イベントが持つ枠 ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationSlotEvent.java) |
| 24 | [AcceptReservationRequestCommand.java](予約受付から席の解放まで/AcceptReservationRequestCommand.java) | 枠を確保できた予約の受理を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/AcceptReservationRequestCommand.java) |
| 25 | [FailReservationRequestCommand.java](予約受付から席の解放まで/FailReservationRequestCommand.java) | 枠を確保できなかった予約を失敗として処理するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/FailReservationRequestCommand.java) |
| 26 | [RequestTransitionResult.java](予約受付から席の解放まで/RequestTransitionResult.java) | 受理や失敗への遷移の結果を返し、先に取消が成立した場合を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/RequestTransitionResult.java) |
| 27 | [ReservationRequestAcceptedEvent.java](予約受付から席の解放まで/ReservationRequestAcceptedEvent.java) | 予約が受理され、枠確保済みになった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRequestAcceptedEvent.java) |
| 28 | [ReservationRequestFailedEvent.java](予約受付から席の解放まで/ReservationRequestFailedEvent.java) | 予約が枠を確保できず失敗した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRequestFailedEvent.java) |
| 29 | [ApproveReservationCommand.java](予約受付から席の解放まで/ApproveReservationCommand.java) | 枠を確保した予約の承認を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/ApproveReservationCommand.java) |
| 30 | [ReservationApprovedEvent.java](予約受付から席の解放まで/ReservationApprovedEvent.java) | 予約が承認された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationApprovedEvent.java) |
| 31 | [RejectReservationCommand.java](予約受付から席の解放まで/RejectReservationCommand.java) | 予約の却下を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/RejectReservationCommand.java) |
| 32 | [ReservationRejectedEvent.java](予約受付から席の解放まで/ReservationRejectedEvent.java) | 予約が却下され、確保した席の解放が必要になった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRejectedEvent.java) |
| 33 | [CancelReservationCommand.java](予約受付から席の解放まで/CancelReservationCommand.java) | 予約の取消を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/CancelReservationCommand.java) |
| 34 | [ReservationCancelledEvent.java](予約受付から席の解放まで/ReservationCancelledEvent.java) | 予約が取り消された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationCancelledEvent.java) |
| 35 | [CompleteReservationCommand.java](予約受付から席の解放まで/CompleteReservationCommand.java) | 承認済みの予約の完了を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/CompleteReservationCommand.java) |
| 36 | [ReservationCompletedEvent.java](予約受付から席の解放まで/ReservationCompletedEvent.java) | 予約が完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationCompletedEvent.java) |
| 37 | [CancelOverbookedReservationCommand.java](予約受付から席の解放まで/CancelOverbookedReservationCommand.java) | 定員超過の対象になった予約の取消を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/CancelOverbookedReservationCommand.java) |
| 38 | [OverbookingResolutionRequiredEvent.java](予約受付から席の解放まで/OverbookingResolutionRequiredEvent.java) | 完了済みの超過予約に手動調停が必要になった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/OverbookingResolutionRequiredEvent.java) |
| 39 | [ReservationStatus.java](予約受付から席の解放まで/ReservationStatus.java) | 予約集約の状態を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/ReservationStatus.java) |
| 40 | [ReservationEvent.java](予約受付から席の解放まで/ReservationEvent.java) | 各予約イベントが持つ予約 ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationEvent.java) |
| 41 | [ReservationCancellationHandler.java](予約受付から席の解放まで/ReservationCancellationHandler.java) | 予約の取消・却下を受け、枠へ席の解放を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationCancellationHandler.java) |
| 42 | [ReservationProjection.java](予約受付から席の解放まで/ReservationProjection.java) | 予約状態と残席をそれぞれのイベントで更新し、再構築に備えて投影を消去できます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjection.java) |
| 43 | [ReservationView.java](予約受付から席の解放まで/ReservationView.java) | 予約 ID ごとの照会用の状態を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationView.java) |
| 44 | [ReservationViewRepository.java](予約受付から席の解放まで/ReservationViewRepository.java) | 予約の照会行を取得し、状態を更新します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationViewRepository.java) |
| 45 | [SlotAvailability.java](予約受付から席の解放まで/SlotAvailability.java) | 枠の定員と残席を保持するリードモデルです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/SlotAvailability.java) |
| 46 | [SlotAvailabilityRepository.java](予約受付から席の解放まで/SlotAvailabilityRepository.java) | 席の確保・解放に応じて投影の残席を更新します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/SlotAvailabilityRepository.java) |
| 47 | [ReservationStatusQueryService.java](予約受付から席の解放まで/ReservationStatusQueryService.java) | 予約 ID で投影を取得し、状態を応答に変換します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationStatusQueryService.java) |
| 48 | [ReservationStatusResponse.java](予約受付から席の解放まで/ReservationStatusResponse.java) | 予約の照会結果を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationStatusResponse.java) |
| 49 | [ReservationApplication.java](予約受付から席の解放まで/ReservationApplication.java) | HTTP 受付と照会の構成を取り込み、キューの定期実行を有効にします。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/ReservationApplication.java) |
| 50 | [PooledProcessorDefaultConfig.java](予約受付から席の解放まで/PooledProcessorDefaultConfig.java) | ストリーミング型の既定と例外伝播を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/config/PooledProcessorDefaultConfig.java) |

関連するテスト・設定の原典

- [HTTP で受付・照会・取消・再確保を検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationHttpIntegrationTest.java)
- [確保の競合と取消を検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_01/ReservationEndToEndTest.java)
- [取消と確保結果の順序、解放失敗を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_01/application/saga/SlotClaimSagaTest.java)
- [既定のプロセッサを取り込む設定](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [シリアライザ設定](../src/main/resources/application.properties)

## 定員超過の事後調停

独立した調停例です。結合テストは通常の枠アダプタで枠を作り、別モデルが作った超過確保イベントをイベントストアに直接記録します。別モデルを呼ぶアプリ側の受付やコマンドハンドラは原典にありません。投影後に調停が取消を求め、取消イベントが出れば枠アダプタが席を解放します。結合テストが検査するのは、先に取消済みなら二重に取り消さず、完了済みなら手動対応を残す経路です。

通常の枠モデルの閲覧名は `ReservationSlot（通常枠）.java`、残席投影側のリポジトリの閲覧名は `SlotAvailabilityRepository（残席投影）.java` です。原典ではそれぞれ `ReservationSlot`、`SlotAvailabilityRepository` というクラス・インターフェース名です。別モデルの確保メソッド、枠イベント型、取消ハンドラの「削除済み」は旧紙面への注記です。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [ReservationSlotAggregateAdapter.java](定員超過の事後調停/ReservationSlotAggregateAdapter.java) | 枠の作成・確保・解放を受け、枠の事実を発行します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationSlotAggregateAdapter.java) |
| 2 | [ReservationSlot（通常枠）.java](定員超過の事後調停/ReservationSlot（通常枠）.java) | 枠の定員と確保者から確保・解放を判断し、イベントで状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReservationSlot.java) |
| 3 | [CreateReservationSlotCommand.java](定員超過の事後調停/CreateReservationSlotCommand.java) | 定員と時間帯を指定して枠の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/CreateReservationSlotCommand.java) |
| 4 | [TimeRange.java](定員超過の事後調停/TimeRange.java) | 予約を受け付ける時間帯を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/TimeRange.java) |
| 5 | [ReservationSlotCreatedEvent.java](定員超過の事後調停/ReservationSlotCreatedEvent.java) | 定員を持つ枠が作られた事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationSlotCreatedEvent.java) |
| 6 | [ClaimSlotCommand.java](定員超過の事後調停/ClaimSlotCommand.java) | 指定の予約に席を確保するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ClaimSlotCommand.java) |
| 7 | [ClaimSlotResult.java](定員超過の事後調停/ClaimSlotResult.java) | 確保コマンドの応答として、処理結果を呼び出し元へ返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ClaimSlotResult.java) |
| 8 | [SlotClaimedEvent.java](定員超過の事後調停/SlotClaimedEvent.java) | 指定の予約が席を確保した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimedEvent.java) |
| 9 | [SlotClaimFailedEvent.java](定員超過の事後調停/SlotClaimFailedEvent.java) | 指定の予約が席を確保できなかった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimFailedEvent.java) |
| 10 | [ReleaseSlotCommand.java](定員超過の事後調停/ReleaseSlotCommand.java) | 指定の予約が確保した席の解放を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReleaseSlotCommand.java) |
| 11 | [ReleaseSlotResult.java](定員超過の事後調停/ReleaseSlotResult.java) | 解放コマンドの応答として、処理結果を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReleaseSlotResult.java) |
| 12 | [SlotReleasedEvent.java](定員超過の事後調停/SlotReleasedEvent.java) | 指定の予約が確保していた席を解放した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotReleasedEvent.java) |
| 13 | [ReservationSlotEvent.java](定員超過の事後調停/ReservationSlotEvent.java) | 各枠イベントが持つ枠 ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationSlotEvent.java) |
| 14 | [ReservationSlot.java](定員超過の事後調停/ReservationSlot.java) | 定員を超えても重複のない確保イベントを作り、テストが既存の枠の履歴に記録します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_24/ReservationSlot.java) |
| 15 | [ReservationProjection.java](定員超過の事後調停/ReservationProjection.java) | 予約状態と残席をそれぞれのイベントで更新し、再構築に備えて投影を消去できます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjection.java) |
| 16 | [ReservationView.java](定員超過の事後調停/ReservationView.java) | 予約 ID ごとの照会用の状態を保持します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationView.java) |
| 17 | [ReservationViewRepository.java](定員超過の事後調停/ReservationViewRepository.java) | 予約の照会行を取得し、状態を更新します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationViewRepository.java) |
| 18 | [SlotAvailability.java](定員超過の事後調停/SlotAvailability.java) | 枠の定員と残席を保持するリードモデルです。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/SlotAvailability.java) |
| 19 | [SlotAvailabilityRepository（残席投影）.java](定員超過の事後調停/SlotAvailabilityRepository（残席投影）.java) | 席の確保・解放に応じて投影の残席を更新します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/SlotAvailabilityRepository.java) |
| 20 | [JpaSlotAvailabilityRepository.java](定員超過の事後調停/JpaSlotAvailabilityRepository.java) | 投影側の定員と残席から確保数を計算して調停側に渡します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_24/JpaSlotAvailabilityRepository.java) |
| 21 | [SlotAvailabilityRepository.java](定員超過の事後調停/SlotAvailabilityRepository.java) | 調停が使う定員と確保数の取得方法を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_24/SlotAvailabilityRepository.java) |
| 22 | [OverbookingReconciliationHandler.java](定員超過の事後調停/OverbookingReconciliationHandler.java) | 投影後に定員超過を検知して予約の取消を指示し、再生時は送信を控えます。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationHandler.java) |
| 23 | [ReservationAggregateAdapter.java](定員超過の事後調停/ReservationAggregateAdapter.java) | 予約コマンドを受け、状態遷移の結果を返し、事実を発行します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationAggregateAdapter.java) |
| 24 | [Reservation.java](定員超過の事後調停/Reservation.java) | 予約の受理・承認・取消・完了を判断し、履歴から予約の状態を復元します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java) |
| 25 | [RequestReservationCommand.java](定員超過の事後調停/RequestReservationCommand.java) | 指定の参加者と枠で予約の申込を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/RequestReservationCommand.java) |
| 26 | [ReservationRequestedEvent.java](定員超過の事後調停/ReservationRequestedEvent.java) | 申込が記録され、予約が仮予約になった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRequestedEvent.java) |
| 27 | [AcceptReservationRequestCommand.java](定員超過の事後調停/AcceptReservationRequestCommand.java) | 枠を確保できた予約の受理を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/AcceptReservationRequestCommand.java) |
| 28 | [FailReservationRequestCommand.java](定員超過の事後調停/FailReservationRequestCommand.java) | 枠を確保できなかった予約を失敗として処理するよう依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/FailReservationRequestCommand.java) |
| 29 | [RequestTransitionResult.java](定員超過の事後調停/RequestTransitionResult.java) | 受理や失敗への遷移の結果を返し、先に取消が成立した場合を区別します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/RequestTransitionResult.java) |
| 30 | [ReservationRequestAcceptedEvent.java](定員超過の事後調停/ReservationRequestAcceptedEvent.java) | 予約が受理され、枠確保済みになった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRequestAcceptedEvent.java) |
| 31 | [ReservationRequestFailedEvent.java](定員超過の事後調停/ReservationRequestFailedEvent.java) | 予約が枠を確保できず失敗した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRequestFailedEvent.java) |
| 32 | [ApproveReservationCommand.java](定員超過の事後調停/ApproveReservationCommand.java) | 枠を確保した予約の承認を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/ApproveReservationCommand.java) |
| 33 | [ReservationApprovedEvent.java](定員超過の事後調停/ReservationApprovedEvent.java) | 予約が承認された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationApprovedEvent.java) |
| 34 | [RejectReservationCommand.java](定員超過の事後調停/RejectReservationCommand.java) | 予約の却下を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/RejectReservationCommand.java) |
| 35 | [ReservationRejectedEvent.java](定員超過の事後調停/ReservationRejectedEvent.java) | 予約が却下され、確保した席の解放が必要になった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRejectedEvent.java) |
| 36 | [CancelReservationCommand.java](定員超過の事後調停/CancelReservationCommand.java) | 予約の取消を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/CancelReservationCommand.java) |
| 37 | [ReservationCancelledEvent.java](定員超過の事後調停/ReservationCancelledEvent.java) | 予約が取り消された事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationCancelledEvent.java) |
| 38 | [CompleteReservationCommand.java](定員超過の事後調停/CompleteReservationCommand.java) | 承認済みの予約の完了を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/CompleteReservationCommand.java) |
| 39 | [ReservationCompletedEvent.java](定員超過の事後調停/ReservationCompletedEvent.java) | 予約が完了した事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationCompletedEvent.java) |
| 40 | [CancelOverbookedReservationCommand.java](定員超過の事後調停/CancelOverbookedReservationCommand.java) | 定員超過の対象になった予約の取消を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/CancelOverbookedReservationCommand.java) |
| 41 | [OverbookingResolutionRequiredEvent.java](定員超過の事後調停/OverbookingResolutionRequiredEvent.java) | 完了済みの超過予約に手動調停が必要になった事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/OverbookingResolutionRequiredEvent.java) |
| 42 | [ReservationStatus.java](定員超過の事後調停/ReservationStatus.java) | 予約集約の状態を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/ReservationStatus.java) |
| 43 | [ReservationEvent.java](定員超過の事後調停/ReservationEvent.java) | 各予約イベントが持つ予約 ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationEvent.java) |
| 44 | [ReservationCancellationHandler.java](定員超過の事後調停/ReservationCancellationHandler.java) | 取消・却下を受け、枠へ席の解放を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationCancellationHandler.java) |
| 45 | [ReservationStatusQueryService.java](定員超過の事後調停/ReservationStatusQueryService.java) | 予約 ID で投影を取得し、状態を応答に変換します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationStatusQueryService.java) |
| 46 | [ReservationStatusResponse.java](定員超過の事後調停/ReservationStatusResponse.java) | 予約の照会結果を表します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationStatusResponse.java) |
| 47 | [PooledProcessorDefaultConfig.java](定員超過の事後調停/PooledProcessorDefaultConfig.java) | 投影と調停を動かすストリーミング型の既定と例外伝播を設定します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/config/PooledProcessorDefaultConfig.java) |

関連するテスト・設定の原典

- [超過イベントの投入と、集約・投影・調停・照会をつなぐテスト構成](../src/test/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationIntegrationTest.java)
- [別モデルの確保判断を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_24/ReservationSlotTest.java)
- [既定のプロセッサを取り込む設定](../src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [シリアライザ設定](../src/main/resources/application.properties)

## Redisによる残席カウンタ

残席カウンタの独立した例です。枠作成イベントを受けて残席を初期化し、確保時は減算して、超過した分を戻します。テストは枠作成イベントを直接渡して処理を呼びます。枠を作る集約は通常例にありますが、このサービスを予約の確保・解放経路に組み込む構成や、確保処理を呼ぶアプリ側のコードは原典にありません。枠イベント型の「削除済み（旧 9.7）」は旧紙面への注記です。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [RedisSlotCapacityService.java](Redisによる残席カウンタ/RedisSlotCapacityService.java) | 枠作成で残席を初期化し、確保の減算が定員を超えたら戻します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_21/RedisSlotCapacityService.java) |
| 2 | [ReservationSlotCreatedEvent.java](Redisによる残席カウンタ/ReservationSlotCreatedEvent.java) | 枠 ID と定員を残席カウンタへ伝える事実です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationSlotCreatedEvent.java) |
| 3 | [ReservationSlotEvent.java](Redisによる残席カウンタ/ReservationSlotEvent.java) | 枠イベントが共通で持つ枠 ID を定義します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationSlotEvent.java) |
| 4 | [SlotClaimedEvent.java](Redisによる残席カウンタ/SlotClaimedEvent.java) | 指定の予約が席を確保した事実を表す共通の枠イベント型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimedEvent.java) |
| 5 | [SlotClaimFailedEvent.java](Redisによる残席カウンタ/SlotClaimFailedEvent.java) | 指定の予約が席を確保できなかった事実を表す共通の枠イベント型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimFailedEvent.java) |
| 6 | [SlotReleasedEvent.java](Redisによる残席カウンタ/SlotReleasedEvent.java) | 席が解放された事実を表す共通の枠イベント型です。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotReleasedEvent.java) |
| 7 | [SlotCapacityNotInitializedException.java](Redisによる残席カウンタ/SlotCapacityNotInitializedException.java) | 未初期化の枠への確保を構成不備として扱います。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_21/SlotCapacityNotInitializedException.java) |

関連するテスト・設定の原典

- [Redis を使った減算、満席時の復元、未初期化を検査する結合テスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_17/RedisSlotCapacityServiceIntegrationTest.java)
- [カウンタ操作を検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_21/RedisSlotCapacityServiceTest.java)

## サブ枠の作成と振り分け

サブ枠を作る例と行き先を選ぶ例です。定員を四等分できる場合に枠の作成コマンドを送り、予約 ID から振り分け先を計算します。テストは作成コマンドと振り分け結果を個別に検査します。作成コマンドを受ける通常の枠アダプタは予約受付の例で読めます。[通常の枠アダプタ](予約受付から席の解放まで/ReservationSlotAggregateAdapter.java)振り分け先を使って予約を受け付ける呼び出し元は原典にありません。

| 順番 | 閲覧用ファイル | この処理での役割 | 原典 |
| ---: | --- | --- | --- |
| 1 | [SubSlotCreationService.java](サブ枠の作成と振り分け/SubSlotCreationService.java) | 定員を四等分して四つの枠の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotCreationService.java) |
| 2 | [CreateReservationSlotCommand.java](サブ枠の作成と振り分け/CreateReservationSlotCommand.java) | サブ枠ごとの識別子、時間帯、定員で枠の作成を依頼します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/CreateReservationSlotCommand.java) |
| 3 | [SubSlotRouter.java](サブ枠の作成と振り分け/SubSlotRouter.java) | 予約 ID のハッシュから振り分け先のサブ枠 ID を返します。 | [原典](../src/main/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotRouter.java) |

関連するテスト・設定の原典

- [分割できる定員と作成コマンドを検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotCreationServiceTest.java)
- [予約 ID から同じサブ枠を選ぶことを検査するテスト](../src/test/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotRouterTest.java)

## 番号ごとの掲載範囲

| 番号 | 掲載範囲と理由 |
| --- | --- |
| `_01` | 採用。通常の予約アプリで使う集約、サーガ、投影を収録し、調停の例にも結合テストで使う型を収録します。 |
| `_17` | テストのみ。Redis を使った残席カウンタの初期化、満席、超過時の復元を検査します。 |
| `_20` | 採用。HTTP 受付とキューから予約集約へつなぎ、状態を照会します。 |
| `_21` | 採用。枠作成で初期化し、残席を Redis で管理する独立例です。 |
| `_22` | 採用。サブ枠の作成と予約 ID による振り分けの独立例です。 |
| `_24` | 採用。超過確保を許す枠のモデルと、投影後に調停する処理を扱います。 |

Java ファイルは著者の原典に、`// ▶` で始まる解説コメントだけを加えた写しです。`▶` の付かないコメントは著者のものです。ビルド対象は `src/` の側です。
