# 第9章のサンプルを Go で読む

Java の全文：[第9章の完成形](完成形/README.md)

予約の状態と枠の定員は、別々の集約が守る。枠の確保と予約側の受理の間で取消が成立しても、確保済みの席を返すところまで追う。

## 1. この章の核心 【公式】

- 予約集約は申込・受理・承認・却下・取消の状態遷移を守る。予約枠集約は定員と確保者を管理する。
- 枠確保は予約の受理と別の更新である。サーガが結果を結びつけ、取消が受理に先行した場合には席を返す。
- 予約一覧と残席はイベントから読める形に投影する。受付キューに入った時点と、照会に結果が出る時点には間隔がある。
- 定員をその場で守る通常例と、超過を認めて後から調停する別例がある。Redis のカウンタとサブ枠への分割も、それぞれ別の例として提示される。

[事後調停の全文](完成形/定員超過の事後調停/)、[Redis による残席カウンタの全文](完成形/Redisによる残席カウンタ/)、[サブ枠の作成と振り分けの全文](完成形/サブ枠の作成と振り分け/)を読めます。

## 2. 公式サンプルの地図 【公式】

| 単位 | 主な実装 | 主なテスト |
| --- | --- | --- |
| `_01` アプリ入口 | [ReservationApplication.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/ReservationApplication.java) がアプリを起動する。[ReservationOperationsController.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/api/ReservationOperationsController.java) の `createSlot`、`approve`、`cancel` が操作をコマンドに変える。 | [ReservationEndToEndTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/ReservationEndToEndTest.java) が申込から取消、定員1での並行申込、仮予約の取消を検査する。 |
| `_01/application`、`domain/reservation` | [ReservationAggregateAdapter.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationAggregateAdapter.java#L61-L83) の `handle` / `on` が [Reservation.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java#L65-L102) の `cancel` / `applyEvent` をつなぐ。`approve` と `reject` は枠確保済みを条件にする。 | [ReservationAggregateAdapterTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationAggregateAdapterTest.java) と [ReservationTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/ReservationTest.java) が状態遷移や手動対応要求の復元を検査する。 |
| `_01/application`、`domain/slot` | [ReservationSlotAggregateAdapter.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationSlotAggregateAdapter.java#L37-L66) の `handle` / `on` が [ReservationSlot.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReservationSlot.java) の `claimSlot` / `releaseSlot` / `applyEvent` をつなぐ。 | [ReservationSlotAggregateAdapterTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationSlotAggregateAdapterTest.java) と [ReservationSlotTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/domain/ReservationSlotTest.java) が満席・重複・解放を検査する。 |
| `_01/application/saga`、`event` | [SlotClaimSaga.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/saga/SlotClaimSaga.java#L37-L119) の `on` 群が [ReservationRequestedEvent.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/ReservationRequestedEvent.java) を起点に、[SlotClaimedEvent.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimedEvent.java) / [SlotClaimFailedEvent.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/event/SlotClaimFailedEvent.java) を予約側の結果へつなぐ。[ReservationCancellationHandler.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationCancellationHandler.java) の `on` は取消・却下から解放を指示する。 | [SlotClaimSagaTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/application/saga/SlotClaimSagaTest.java) と [ReservationCancellationHandlerTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationCancellationHandlerTest.java) が取消の競合、解放、解放失敗を検査する。 |
| `_01/projection` | [ReservationProjection.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjection.java#L25-L84) の `on` 群が [ReservationView.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationView.java) と [SlotAvailability.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/SlotAvailability.java) を更新し、`reset` で再構築に備える。 | [ReservationProjectionTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjectionTest.java) が残席と一覧の更新・リセットを検査する。 |
| `_17` | 実装は `_21` の Redis 例にある。 | [RedisSlotCapacityServiceIntegrationTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_17/RedisSlotCapacityServiceIntegrationTest.java) が Redis を使い初期化から満席・超過・未初期化までを検査する。 |
| `_20` | [ReservationController.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationController.java) の `requestReservation` は `202 Accepted` を返す。[ReservationRequestQueue.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationRequestQueue.java) の `dispatchNext` は一周期に一件送り、成功時に取り出す。[ReservationStatusQueryService.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationStatusQueryService.java) の `findById` は投影を照会する。 | [ReservationControllerTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationControllerTest.java)、[ReservationRequestQueueTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationRequestQueueTest.java)、[ReservationStatusQueryServiceTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationStatusQueryServiceTest.java)、[ReservationHttpIntegrationTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationHttpIntegrationTest.java) が受付・再送・追跡を検査する。 |
| `_21` | [RedisSlotCapacityService.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_21/RedisSlotCapacityService.java) の `on` が残席を初期化し、`tryClaimSlot` が減算・超過時の加算を行う。未初期化はエラーになる。 | [RedisSlotCapacityServiceTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_21/RedisSlotCapacityServiceTest.java) が初期化・超過・未初期化を検査する。 |
| `_22` | [SubSlotCreationService.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotCreationService.java) の `createSlotWithSubSlots` が定員を4等分し、[SubSlotRouter.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotRouter.java) の `selectSubSlot` が予約IDのハッシュで行き先を決める。 | [SubSlotCreationServiceTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotCreationServiceTest.java) と [SubSlotRouterTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_22/SubSlotRouterTest.java) が分割条件と振り分けを検査する。 |
| `_24` | 別モデル [ReservationSlot.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_24/ReservationSlot.java) の `claimSlot` は超過を許す。[OverbookingReconciliationHandler.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationHandler.java#L31-L40) の `on` が [JpaSlotAvailabilityRepository.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_24/JpaSlotAvailabilityRepository.java) から見た確保数と定員を比べて超過の取消を指示する。 | [ReservationSlotTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_24/ReservationSlotTest.java)、[JpaSlotAvailabilityRepositoryTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_24/JpaSlotAvailabilityRepositoryTest.java)、[OverbookingReconciliationHandlerTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationHandlerTest.java)、[OverbookingReconciliationIntegrationTest.java](src/test/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationIntegrationTest.java) が超過、既取消、完了済みの手動対応を検査する。 |
| `_01/config`、リソース | [PooledProcessorDefaultConfig.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/config/PooledProcessorDefaultConfig.java) と [org.springframework.boot.autoconfigure.AutoConfiguration.imports](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports) が処理方式を設定する。[application.properties](src/main/resources/application.properties) がシリアライザを指定する。 | 構成を使うシナリオは結合テストで読める。 |

## 3. Java を読むための最小限 【公式】

[共通ビルド設定](../build.gradle.kts) の Axon Framework は `4.13.1`。

| 注釈・API | Axon の処理 |
| --- | --- |
| `@Aggregate` / `@AggregateIdentifier` / `@TargetAggregateIdentifier` | 集約を登録し、識別子で対象を選ぶ。コマンドの対象IDに対応する集約をリポジトリ経由で読み込む。 |
| `@CommandHandler` / `AggregateLifecycle.apply` | 型に合うコマンドハンドラを呼ぶ。判断が返したイベントを集約の反映処理につなぎ、保存の確定は Axon に委ねる。 |
| `@EventSourcingHandler` | 新規のイベントでも保存済みのイベントでも、同じ反映用メソッドを呼ぶ。最初のイベントから識別子も設定する。 |
| `@StartSaga` / `@SagaEventHandler` / `associateWith` | `reservationId` でサーガを開始し、`slotId` も関連値に加える。同じ枠の別予約と取り違えないよう、サーガ自身も予約IDを照合する。 |
| `@EventHandler` / `@ResetHandler` / `@DisallowReplay` | 通常のイベント配送、投影リセット時の初期化、リプレイ時のハンドラ除外にそれぞれ用いる。超過調停のコマンド送信はリプレイから除外される。 |

## 4. 公式コードを読む 【公式】

### 予約と枠は、それぞれの状態で判断する

[Reservation.java の 65–72 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java#L65-L72)

全文：[Reservation.java](完成形/予約受付から席の解放まで/Reservation.java)

```java
public ReservationCancelledEvent cancel(String reason) {
    if (status != ReservationStatus.TENTATIVE
            && status != ReservationStatus.SLOT_SECURED
            && status != ReservationStatus.CONFIRMED) {
        throw new IllegalStateException("この予約はキャンセルできません");
    }
    return new ReservationCancelledEvent(reservationId, slotId, reason);
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 65–70 | 仮予約・枠確保済み・承認済みからの取消だけを許す。すでに取消済みならここで拒否する。 |
| 71–72 | 許可した取消を事実として返す。枠IDも含めるため、後続の処理は返すべき枠を特定できる。 |

[ReservationAggregateAdapter.java の 60–83 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationAggregateAdapter.java#L60-L83)

全文：[ReservationAggregateAdapter.java](完成形/予約受付から席の解放まで/ReservationAggregateAdapter.java)

```java
@CommandHandler
public void handle(CancelReservationCommand command) {
    AggregateLifecycle.apply(reservation.cancel(command.reason()));
}

@CommandHandler
public void handle(CancelOverbookedReservationCommand command) {
    reservation.cancelOverbooked(command.reason()).ifPresent(AggregateLifecycle::apply);
}

@CommandHandler
public void handle(CompleteReservationCommand command) {
    AggregateLifecycle.apply(reservation.complete());
}

@EventSourcingHandler
public void on(ReservationEvent event) {
    if (event instanceof ReservationRequestedEvent e) {
        this.reservationId = e.reservationId();
        this.reservation = Reservation.from(e);
    } else {
        this.reservation = reservation.applyEvent(event);
    }
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 60–68 | `handle` が `Reservation.cancel` の判断を Axon に渡す。超過取消の入口は、判断がイベントを返した場合にそれを適用する。 |
| 70–73 | 完了コマンドも、判断で得た事実を Axon に渡す。 |
| 75–83 | 最初のイベントで集約IDと状態を組み立て、後続は `Reservation.applyEvent` で反映する。取消イベントの反映は取消済みへの写像で、`Reservation.cancel` は呼ばない。 |

【独自例】[`Reservation.Cancel → raise → apply` と `Rehydrate`](go/reservation.go) が判断・適用・復元を担う。公式では `handle → Reservation.cancel → AggregateLifecycle.apply → on → Reservation.applyEvent` と進む。復元では Axon が保存済みイベントを `on` へ直接届ける。Go 版には Axon 接続口がなく、集約内部の `raise` と `Rehydrate` から同じ `apply` を呼ぶ。 [`Reservation.applyEvent`](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java#L91-L107)

[ReservationSlot.java の 39–56 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReservationSlot.java#L39-L56)

全文：[ReservationSlot.java](完成形/予約受付から席の解放まで/ReservationSlot.java)

```java
public Optional<ReservationSlotEvent> claimSlot(String reservationId) {
    if (claimedReservations.contains(reservationId)) {
        // 確保中の予約からの再指示は何も起こさない
        return Optional.empty();
    }
    if (remaining() <= 0) {
        return Optional.of(new SlotClaimFailedEvent(slotId, reservationId));
    }
    return Optional.of(new SlotClaimedEvent(slotId, reservationId));
}

public Optional<SlotReleasedEvent> releaseSlot(String reservationId) {
    if (!claimedReservations.contains(reservationId)) {
        // 確保していない予約の解放は何も起こさない
        return Optional.empty();
    }
    return Optional.of(new SlotReleasedEvent(slotId, reservationId));
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 39–43 | 同じ予約による再指示ではイベントを増やさない。 |
| 44–48 | 残席が `0` なら確保失敗を記録できる形で返す。空きがあれば確保の事実を返す。 |
| 50–56 | 対象予約が実際に席を持つときだけ解放の事実を返す。 |

[ReservationSlot.java の 58–75 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReservationSlot.java#L58-L75)

全文：[ReservationSlot.java](完成形/予約受付から席の解放まで/ReservationSlot.java)

```java
public ReservationSlot applyEvent(ReservationSlotEvent event) {
    return switch (event) {
        case ReservationSlotCreatedEvent e -> from(e);
        case SlotClaimedEvent e -> {
            var newSet = new HashSet<>(claimedReservations);
            newSet.add(e.reservationId());
            yield new ReservationSlot(slotId, capacity, Set.copyOf(newSet));
        }
        case SlotReleasedEvent e -> {
            var newClaimed = new HashSet<>(claimedReservations);
            newClaimed.remove(e.reservationId());
            yield new ReservationSlot(slotId, capacity, Set.copyOf(newClaimed));
        }
        case SlotClaimFailedEvent e -> {
            // 失敗は記録するだけで状態を変えない
            yield this;
        }
    };
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 58–60 | 作成の事実から枠を組み立てる。 |
| 61–70 | 確保なら集合に追加し、解放なら削除した新しい状態を返す。 |
| 71–75 | 確保失敗は履歴に残るが、枠の確保者は変わらない。 |

【独自例】[`Slot.Claim`、`Release`、`apply`、`restoreSlot`](go/slot.go) が対応する。公式では `ReservationSlotAggregateAdapter.handle` が判断の結果を `AggregateLifecycle.apply` へ渡す。新規適用と復元で同じ `on` が呼ばれ、`ReservationSlot.from` または `applyEvent` で状態を作る。 [`ReservationSlotAggregateAdapter`](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationSlotAggregateAdapter.java#L36-L66)

### 取消を記録してから席を返す

[ReservationCancellationHandler.java の 22–33 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationCancellationHandler.java#L22-L33)

全文：[ReservationCancellationHandler.java](完成形/予約受付から席の解放まで/ReservationCancellationHandler.java)

```java
@EventHandler
public void on(ReservationCancelledEvent event) {
    commandGateway.sendAndWait(
        new ReleaseSlotCommand(event.slotId(), event.reservationId()));
}

// 却下も確保済みの枠を解放する
@EventHandler
public void on(ReservationRejectedEvent event) {
    commandGateway.sendAndWait(
        new ReleaseSlotCommand(event.slotId(), event.reservationId()));
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 22–26 | 取消の事実を受けて、予約ID付きの枠解放コマンドを送り、その処理結果を待つ。 |
| 28–33 | 却下でも席を返す。枠の更新は同じ解放コマンドに集約する。 |

[SlotClaimSaga.java の 53–71 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/saga/SlotClaimSaga.java#L53-L71)

全文：[SlotClaimSaga.java](完成形/予約受付から席の解放まで/SlotClaimSaga.java)

```java
@SagaEventHandler(associationProperty = "slotId")
public void on(SlotClaimedEvent event) {
    if (!event.reservationId().equals(this.reservationId)) return;
    switch (state) {
        case CLAIMING -> acceptReservation();
        case CLAIMING_CANCELLED, FAILING -> releaseSlotAndEnd();
        case ACCEPTING -> { /* 重複配信は無視 */ }
    }
}

@SagaEventHandler(associationProperty = "slotId")
public void on(SlotClaimFailedEvent event) {
    if (!event.reservationId().equals(this.reservationId)) return;
    switch (state) {
        case CLAIMING -> failReservation("予約枠に空きがありません");
        case CLAIMING_CANCELLED -> SagaLifecycle.end();
        case ACCEPTING, FAILING -> { /* 重複配信は無視 */ }
    }
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 53–55、63–65 | Axon が枠IDでイベントを届ける。同じ枠に複数の予約があるため、サーガは予約IDも確認する。 |
| 56–60 | 確保できた場合は予約に受理を指示する。すでに先行した取消を知っていれば、受理の代わりに席を返す。 |
| 66–70 | 満席なら申込失敗を指示する。取消済みの場合は、返す席がないので終了する。 |

サーガがまだ取消イベントを受け取っていなくても、受理コマンドが `ALREADY_CANCELLED` を返せば席を返す。公式コメントは、解放処理が例外になった場合にサーガと処理位置をロールバックして再処理する意図を示している。 [`SlotClaimSaga.acceptReservation`、`releaseSlotAndEnd`](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/saga/SlotClaimSaga.java#L95-L120)

【独自例】[`Bookings.ReleaseClosed` と `ResolveClaim`](go/booking.go) はそれぞれ取消・却下からの解放と確保結果を受けた補償に当たる。定員 `1` で `r-1` の確保後に予約の取消が先に成立すると、遅れて結果を受けた `ResolveClaim` が席を戻す。解放が重複しても枠のイベントは増えない。 [`TestLateClaimIsCompensated`](go/booking_test.go)

### 確保を優先する別例では投影後に定員超過を調停する

[OverbookingReconciliationHandler.java の 30–41 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationHandler.java#L30-L41)

同じ例で、[残席の投影](完成形/定員超過の事後調停/ReservationProjection.java)と[投影の残席を調停側へ渡す JPA アダプタ](完成形/定員超過の事後調停/JpaSlotAvailabilityRepository.java)も全文で読めます。

全文：[OverbookingReconciliationHandler.java](完成形/定員超過の事後調停/OverbookingReconciliationHandler.java)

```java
// リプレイ中は超過取消を送らない。
@DisallowReplay
@EventHandler
public void on(SlotClaimedEvent event) {
    var claimed = slotAvailabilityRepository.countClaimed(event.slotId());
    var capacity = slotAvailabilityRepository.getCapacity(event.slotId());
    if (claimed > capacity) {
        commandGateway.sendAndWait(
            new CancelOverbookedReservationCommand(
                event.reservationId(), "定員超過のため取り消されました"));
    }
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 30–33 | 確保の事実を受ける。投影の再構築で同じ事実が流れても、`@DisallowReplay` によって取消を送り直さない。 |
| 34–36 | 確保数と定員を照会する。公式では投影と同じ処理グループで、その更新後に調停を実行する構成になっている。 |
| 37–41 | 超過していれば、今処理しているイベントの予約を対象に超過取消を指示する。 |

`_01` は定員を確保前に確認する。`_24` の枠モデルは重複を弾いても定員にかかわらず確保を返し、調停が後から定員を回復する。例えば定員 `1` で確保数が `2` になった `r-2` のイベントを処理すると、`r-2` に超過取消を送る。予約がすでに完了していれば `Reservation.cancelOverbooked` は手動対応要求を一度だけ記録する。 [`_24 の ReservationSlot.claimSlot`](src/main/java/org/example/cqrsesbooksamples/chapter09/_24/ReservationSlot.java#L19-L25) [`Reservation.cancelOverbooked`](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java#L81-L102)

【独自例】[`Slot.Claim`](go/slot.go) は `_01` の事前制約に従う。[`Bookings.ResolveClaim`](go/booking.go) は取消が先行したときの別の補償を扱う。超過調停は、投影を参照することとリプレイ時の副作用抑止が論点なので、公式コードで追う。

### 残席と予約一覧は異なる事実で進む

[ReservationProjection.java の 31–59 行](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjection.java#L31-L59)

全文：[ReservationProjection.java](完成形/予約受付から席の解放まで/ReservationProjection.java)

```java
@EventHandler
public void on(ReservationSlotCreatedEvent event) {
    slotAvailabilityRepository.save(new SlotAvailability(event.slotId(), event.slotDate(), event.capacity(), event.capacity()));
}

@EventHandler
public void on(SlotClaimedEvent event) {
    slotAvailabilityRepository.decrementRemaining(event.slotId());
}

@EventHandler
public void on(SlotReleasedEvent event) {
    slotAvailabilityRepository.incrementRemaining(event.slotId());
}

@EventHandler
public void on(ReservationRequestedEvent event) {
    reservationViewRepository.save(new ReservationView(event.reservationId(), event.slotId(), event.participantId(), "TENTATIVE"));
}

@EventHandler
public void on(ReservationRequestAcceptedEvent event) {
    reservationViewRepository.updateStatus(event.reservationId(), "SLOT_SECURED");
}

@EventHandler
public void on(ReservationRequestFailedEvent event) {
    reservationViewRepository.updateStatus(event.reservationId(), "FAILED");
}
```

| 行 | CQRS / ES としての役割 |
| --- | --- |
| 31–34 | 枠作成では定員を初期の空きにする。 |
| 36–44 | 確保・解放から空きを増減する。取消の事実だけでは空きは増えない。 |
| 46–59 | 申込から仮予約の行を作り、確保済みや失敗を後続イベントで表示する。取消表示も別の `on` が予約一覧だけを更新する。 |

投影のリセット時は既存の照会行を消し、履歴を再生して作り直す。 [`ReservationProjection.reset`](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjection.java#L25-L29)

【独自例】[`Projection.RefreshSlot` と `RefreshReservation`](go/booking.go) が照会用の値を作る。公式は処理位置を持つプロセッサから事実を受け取り、Go 版は呼び手が履歴を読み直す。取消が保存されても読み取りモデルは更新されるまで承認済みを表示できる。定員の判定には最新の枠集約を使う。 [`ReservationProjection.on(ReservationCancelledEvent)`](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjection.java#L71-L74)

## 5. 実際の値で追う

【独自例】会議室 `room-a` の定員を `1`、予約IDを `r-1`、主催者を `勉強会` とする。版は Go 版で保存済みイベントを数えた値で、空の列を `0` とする。

| 操作 | 結果と版 【独自例】 | 対応するメソッド 【公式】 | Go 関数 【独自例】 |
| --- | --- | --- | --- |
| 枠を作成 | 枠版 `1`、空き `1` | `ReservationSlot.create` | `Bookings.CreateSlot` |
| 予約を申込 | 予約版 `1`、仮予約。主催者名は事実に含める | `Reservation.request` | `Bookings.Request` |
| 席を確保 | 枠版 `2`、確保者 `r-1`、空き `0` | `ReservationSlot.claimSlot`、`SlotClaimSaga.on(ReservationRequestedEvent)` | `Bookings.Claim` |
| 確保結果を受理 | 予約版 `2`、枠確保済み | `SlotClaimSaga.on(SlotClaimedEvent)`、`Reservation.acceptRequest` | `Bookings.ResolveClaim` |
| 承認 | 予約版 `3`、承認済み | `Reservation.approve` | `Bookings.Approve` |
| 取消 | 予約版 `4`、取消済み。枠版はまだ `2` | `ReservationAggregateAdapter.handle(CancelReservationCommand)`、`Reservation.cancel` | `Bookings.Cancel`、`Reservation.Cancel` |
| 枠解放と投影 | 枠版 `3`、空き `1`。投影を更新すると一覧も取消済み | `ReservationCancellationHandler.on`、`ReservationProjection.on` | `Bookings.ReleaseClosed`、`Projection.RefreshSlot`、`RefreshReservation` |

席を確保した直後、受理より前に取り消す別経路では、予約の履歴は `requested → reservationCancelled` で版 `2` になる。遅れて `ClaimResult` を受けた `ResolveClaim` が枠版 `3` に `slotReleased` を追記する。満席なら `claimFailed` を記録し、`ResolveClaim` は予約を枠確保失敗へ進める。

### 二つのハンドラと凝集性 【独自例】

**ユースケースが集約に頼む業務操作は `Cancel` 一つでよい。** 承認済みの予約版 `3` を `Rehydrate` で組み立て、`Cancel` が新しい取消を判断する。通った場合に集約内部の `raise` が `apply` を呼び、未保存の事実を積む。

```mermaid
flowchart TB
    H["保存済みイベント"] -->|Rehydrate| A["集約内部の apply"]
    C["ユースケースが Cancel を呼ぶ"] --> D["予約集約が現在状態を判断"]
    D -->|承認済みなら raise| A
    D -.->|取消済み| E["ErrAlreadyCancelled"]
    classDef normal fill:#162436,stroke:#8ab6ec,color:#f2f2f2,stroke-width:2px
    classDef failed fill:#2e1216,stroke:#ff1f2a,color:#f2f2f2,stroke-width:2px,stroke-dasharray:5 3
    class H,A,C,D normal
    class E failed
```

復元は過去の取消を現行ルールで再審査せず、`apply` で状態に写す。新規と復元が同じ反映を使うため、呼び手は反映順を知らずに済み、取消ルールを変える箇所も集約内に収まる。集約には状態と枠IDを置き、取消判断や枠の特定に使わない主催者名は申込イベントと投影に置く。

### 定員を守る場所を変える 【公式】

通常の `_01` では枠が最後の1席を守る。`_24` の別例では枠が超過を許し、残席の投影を更新した後に、調停ハンドラが定員超過を検出してそのイベントの予約に取消を指示する。結合テストでは通常の枠アダプタを使い、超過を許す別モデルが返した確保イベントを履歴に直接追記して調停を検査する。 [結合テスト](src/test/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationIntegrationTest.java#L82-L88) [OverbookingReconciliationHandler.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_24/OverbookingReconciliationHandler.java#L31-L40) [Reservation.java](src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java#L65-L102)

Redis の別例では、枠作成の投影から空きカウンタを用意し、減算後に負なら加算して戻す。未初期化は満席と区別する。減算と戻しは別の呼び出しなので、その間の停止や再送とイベント列の整合は運用設計の論点になる（推論）。 [`RedisSlotCapacityService`](src/main/java/org/example/cqrsesbooksamples/chapter09/_21/RedisSlotCapacityService.java#L28-L57)

受付キューの応答 `202 Accepted` は申込の受付を示し、枠確保や承認は後続の処理に任せる。照会は投影を読むため、受け付けた直後に予約一覧の行がまだない場合を扱う必要がある。 [`ReservationController.requestReservation`](src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationController.java) [`ReservationRequestQueue.dispatchNext`](src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationRequestQueue.java#L28-L38) [`ReservationStatusQueryService.findById`](src/main/java/org/example/cqrsesbooksamples/chapter09/_20/ReservationStatusQueryService.java)

【独自例・推論】定員 `8` を `2` 席ずつ四つに分けたとき、三件が同じサブ枠に割り当たると、他のサブ枠に空きがあっても三件目が満席になる。処理を分散する代わりに、全体の残席を一つの判断で使い切る保証が弱まる。

## 6. Axon の自動処理と Go の明示処理の対応表

| Axon 【公式】 | Go 【独自例】 |
| --- | --- |
| コマンドと対象IDからリポジトリを使う | `Bookings.change` が対象履歴を読み、コマンド側メソッドを呼ぶ |
| 新規イベントと履歴を対応する `on` に渡す | `raise` と `Rehydrate` が同じ `apply` に渡す |
| 保存の管理はドメインの外にある。追記のタイミングはサンプルでは未確認 | `Append` が期待版を照合して未保存イベントを追記する |
| サーガと投影のハンドラに配送する | 呼び手が `ResolveClaim`、`ReleaseClosed`、`RefreshSlot` などを駆動する |

この Go 例の期待版は読み込み時点の保存済みイベント件数である。公式サンプルの予約コマンドは対象の集約IDを指定する。

## 7. Go 実装の解説 【独自例】

予約 [集約](go/reservation.go) と [枠集約](go/slot.go) は別々のイベント列を持つ。[予約処理と投影](go/booking.go) が両者の進行をつなぐ。[イベントストア](go/store.go) の追記は、照合と追記を一つのロック区間で行う。

### 状態保存にイベントを添える場合と、イベントソーシングの場合

| 観点 | 現在行を保存する戦術 DDD の例 | イベントソーシングの例 |
| --- | --- | --- |
| `r-1` の取消で確定するもの | 状態を取消済み、版を `3 → 4` に更新し、取消の監査記録を追加 | 期待版 `3` で取消を追記し、イベント列は版 `4` になる |
| 復元の正本 | 版 `4` の現在行。監査記録が手元になくても読める | `requested → slotAccepted → reservationApproved → reservationCancelled` の列 |
| 楽観ロック | 保存時に現在行の版が期待版と一致することを確認 | 追記時に保存済みイベント数が期待版と一致することを確認 |

[現在行の模型](go/current_row.go) と `TestCurrentRowRestoresWithoutAudit` は復元に使う情報の違いを示す。どちらも状態の判断は集約に置ける。本番で現在行とイベントを一緒に確定するなら、同じトランザクションで書くなど、片方だけが残らない仕組みが必要になる。

## 8. 動かし方

リポジトリのルートで実行する。

```sh
go test ./reservation/...
```

## 9. 失敗例と試す問い 【独自例】

[並行実行と補償のテスト](go/booking_test.go) では、二つの処理が同じ版から判断を済ませた後、別々の goroutine で保存する。同時取消は期待版 `3` の片方、同時確保は最後の1席を読んだ期待版 `1` の片方だけが成功し、もう片方は `ErrConflict` になる。再読込後はそれぞれ二重取消、満席として判断できる。

1. `Append` の版チェックを外し、同時確保のテストを走らせる。定員 `1` の枠に何人残るか。
2. 確保が届く前に予約版 `2` の取消を保存した場合、解放の指示を重複して実行すると枠イベントは何件増えるか。
3. `apply` で現在の許可条件を再確認したと仮定する。将来「仮予約は取消不可」に変わると、以前に取消した仮予約の復元に何が起きるか。
4. 超過を事後調停する公式例で、対象が完了済みなら通常の取消と何が変わるか。`Reservation.cancelOverbooked` と結合テストを照合する。

## 10. 簡略化と限界 【独自例】

イベント列と投影はメモリに置き、投影は呼び手がストリーム単位で再計算する。`ClaimResult` の配信・再送、サーガの永続化、受付キュー、Redis、サブ枠、事後の超過調停は公式コードの読み取りに限った。模型では確保から受理までにプロセスが停止すると確保結果を失いうる。本番では保存済みイベントからの再開位置、再配送時の冪等性、解放失敗の再試行、未完了プロセスの監視が必要になる。

## 11. 抜けの点検 【公式】

- 本体 `_01` とその `api`、`application`、`application/saga`、`config`、`domain`、`domain/reservation`、`domain/slot`、`event`、`projection`、本体の `_20`、`_21`、`_22`、`_24` は地図で扱った。テストの `_01`（`application`、`application/saga`、`domain`、`domain/reservation`、`projection` を含む）、`_17`、`_20`、`_21`、`_22`、`_24` も地図で扱った。
- `_01` の集約・取消・サーガ・投影と `_24` の調停を公式コードを読む節で扱った。`_20`、`_21`、`_22` は値の追跡でも扱った。Go は通常の予約処理を再現するため、受付、Redis、サブ枠、超過調停は公式例で説明した。
- `src/main/resources` と `META-INF/spring` は設定欄で扱った。DTO・コマンド等の全フィールドは、遷移や整合性の判断に使うものに絞った。この章に公式スニペット用ディレクトリはない。
