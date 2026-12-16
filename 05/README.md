# 第5章の自作演習 ― 会議室予約を出来事から組み立てる

第5章専用の公式 Java はありません。Java の全文は、関連する予約サンプルを収めた[第9章の完成形](../reservation/完成形/README.md)で読めます。

公式サンプルに第5章専用のコードはない。この章は教材の自作演習であり、書籍本文は確認できていない。

## 1. この章の核心 【独自例】

- 「確定してほしい」と「確定した」を分ける。後続処理は判断を通った事実を起点にする。
- 最後の1席を守る判断は枠に集める。予約ごとの状態からは、他の予約が席を取ったか分からない。
- 枠の確保後に取り消されたら、席を返すポリシーが必要になる。空き状況と予約一覧の表示も出来事から更新する。

## 2. 公式サンプルの地図 【公式】

公式コードなし。

## 3. Java を読むための最小限

Axon の注釈と予約の対応は [第9章の教材](../reservation/README.md) で扱う。

## 4. 実際の値で追う 【独自例】

### 演習問題

`room-a` の `10:00–11:00` の会議室枠に、定員 `1` で `r-1` と `r-2` が申し込む。`r-1` を確定した後で利用者が取り消す。

1. 起きたことを過去形で並べる。最後の席を取れなかった場合と、取消後に席が戻る場合も含める。
2. 出来事を起こす依頼と、その依頼を許可する条件を記す。同じ予約を二度確定しようとした場合を加える。
3. 誰が条件を守り、誰が次の依頼を出し、誰が画面表示を変えるかを決める。

### 解答例

| コマンド | 集約と判断 | イベント | ポリシー・読み取りモデル |
| --- | --- | --- | --- |
| `r-1` を申し込む | 予約が受付を判断 | `BookingRequested(r-1)` | 枠確保を指示し、一覧に申込中を表示 |
| `r-1` の席を確保する | 枠 `room-a` の空きは `1` | `SlotClaimed(room-a, r-1)` | 予約を進め、空き `0` を表示 |
| `r-2` の席を確保する | 同じ枠の空きは `0` | `SlotClaimFailed(room-a, r-2)` | `r-2` 側に失敗を伝える |
| `r-1` を確定する | 予約は申込中かつ枠確保済み | `BookingConfirmed(r-1)` | 一覧を確定に更新 |
| `r-1` を取り消す | 予約が取消可能 | `BookingCancelled(r-1)` | `r-1` の席の解放を指示 |
| `r-1` の席を解放する | 枠が `r-1` の確保を確認 | `SlotReleased(room-a, r-1)` | 空き `1` を表示 |

**取消後の枠解放は誰がつなぐか**

```mermaid
flowchart TB
    R["予約 r-1 が取消を記録"] -->|BookingCancelled| P["ポリシー"]
    P -->|r-1 の席を解放| S["枠 room-a が確保者を確認"]
    S -->|SlotReleased| V["空き状況を 0 から 1 に更新"]
    classDef normal fill:#162436,stroke:#8ab6ec,color:#f2f2f2,stroke-width:2px
    classDef done fill:#153126,stroke:#85cfa6,color:#f2f2f2,stroke-width:2px
    class R,P,S normal
    class V done
```

### 演習の答えを第9章の実装で探す

Go 演習は席を確保済みと仮定して確定を試す。第9章では枠を確保した事実の受理と、その後の承認を別々に扱う。

| 設計の答え 【独自例】 | 第9章の実装 【公式】 | 第9章の Go 版 【独自例】 |
| --- | --- | --- |
| 申込のコマンドから事実を作る | [`Reservation.request`](../reservation/src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java#L16-L24) が `ReservationRequestedEvent` を返す | [`Bookings.Request`](../reservation/go/booking.go) |
| 最後の席を枠の集約で守る | [`ReservationSlot.claimSlot`](../reservation/src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/slot/ReservationSlot.java#L39-L48) が確保か満席かを決める | [`Slot.Claim`](../reservation/go/slot.go) |
| 確保結果から次のコマンドを決める | [`SlotClaimSaga.on`](../reservation/src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/saga/SlotClaimSaga.java#L53-L71) が予約の受理・失敗や枠解放につなぐ | [`Bookings.ResolveClaim`](../reservation/go/booking.go) |
| 枠確保済みの予約を承認する | [`Reservation.acceptRequest` と `approve`](../reservation/src/main/java/org/example/cqrsesbooksamples/chapter09/_01/domain/reservation/Reservation.java#L31-L46) が段階を分ける | [`Bookings.ResolveClaim` と `Approve`](../reservation/go/booking.go) |
| 取消から席の解放を指示する | [`ReservationCancellationHandler.on`](../reservation/src/main/java/org/example/cqrsesbooksamples/chapter09/_01/application/ReservationCancellationHandler.java#L22-L33) が解放コマンドを送る | [`Bookings.ReleaseClosed`](../reservation/go/booking.go) |
| 事実から空き状況と予約一覧を作る | [`ReservationProjection.on`](../reservation/src/main/java/org/example/cqrsesbooksamples/chapter09/_01/projection/ReservationProjection.java#L31-L59) が二種類の行を更新する | [`Projection.RefreshSlot` と `RefreshReservation`](../reservation/go/booking.go) |

## 5. Axon の自動処理と Go の明示処理の対応表

本章に Axon の処理はない。イベントの保存と復元は [第9章の教材](../reservation/README.md) で扱う。

## 6. Go 実装の解説 【独自例】

`RequestBooking` と `ConfirmBooking` は依頼の型、`BookingRequested` と `BookingConfirmed` は成立した事実の型である。`Booking` は対象IDと現在の段階から「同じ予約を二度確定できない」を守る。 [集約と型](go/booking.go)

## 7. 動かし方

リポジトリのルートで実行する。

```sh
go test ./05/...
```

## 8. 失敗例と試す問い 【独自例】

`TestConfirmRequiresPendingBooking` は別の予約IDで確定を指示すると拒否され、一度確定した予約を再度確定しても新しい事実が得られないことを確かめる。 [テスト](go/booking_test.go)

1. `Confirm` から段階の条件を外すと、何の事実が二度届くか。テストで確かめる。
2. 取消後に別の予約が同じ枠を確保するとき、どちらの集約が何を判断するか。解答表に一行足す。
3. 画面では空き `1` でも、枠がすでに満席なら何を返すか。判断に使うデータを選ぶ。

## 9. 簡略化と限界 【独自例】

Go 演習は予約の状態をメモリに持ち、イベントを呼び手へ返す。枠確保済みを演習の前提に置く。永続化、配信、取消の補償は第9章で扱う。

## 10. 抜けの点検 【公式】

公式コードなし。
