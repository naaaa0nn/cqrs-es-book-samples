// 紙面照合: 9.2

package org.example.cqrsesbooksamples.chapter09._01.domain.reservation;

import org.example.cqrsesbooksamples.chapter09._01.event.*;

import java.util.Optional;

// ▶ 予約が次の状態に進めるかを判断し、起きた事実から次の状態を作る
public record Reservation(
    String reservationId,
    String slotId,
    String participantId,
    ReservationStatus status,
    boolean overbookingResolutionRequested
) {
    // ▶ 参加者と枠を指定した申込だけを、記録できる申込の事実にする
    public static ReservationRequestedEvent request(String reservationId, String participantId, String slotId) {
        if (participantId == null || participantId.isBlank()) {
            throw new IllegalArgumentException("参加者IDは必須です");
        }
        if (slotId == null || slotId.isBlank()) {
            throw new IllegalArgumentException("予約枠IDは必須です");
        }
        return new ReservationRequestedEvent(reservationId, participantId, slotId);
    }

    // ▶ 申込の履歴から、席の確保結果をまだ受けていない仮予約を作る
    public static Reservation from(ReservationRequestedEvent event) {
        return new Reservation(event.reservationId(), event.slotId(), event.participantId(),
            ReservationStatus.TENTATIVE, false);
    }

    // ▶ 受理より取消が先なら、事実を追加せず呼び出し側に知らせる
    public Optional<ReservationRequestAcceptedEvent> acceptRequest() {
        if (status == ReservationStatus.CANCELLED) {
            return Optional.empty();
        }
        if (status != ReservationStatus.TENTATIVE) {
            throw new IllegalStateException("枠確保できるのは仮予約のときだけです");
        }
        return Optional.of(new ReservationRequestAcceptedEvent(reservationId));
    }

    // ▶ 席を確保できた予約だけが、承認を経て確定に進む
    public ReservationApprovedEvent approve(String approvedBy) {
        if (status != ReservationStatus.SLOT_SECURED) {
            throw new IllegalStateException("承認できるのは枠確保済みのときだけです");
        }
        return new ReservationApprovedEvent(reservationId, approvedBy);
    }

    // ▶ 席を取れなかった結果が届いても、先に成立した取消を上書きしない
    public Optional<ReservationRequestFailedEvent> failRequest(String reason) {
        if (status == ReservationStatus.CANCELLED) {
            return Optional.empty();
        }
        if (status != ReservationStatus.TENTATIVE) {
            throw new IllegalStateException("失敗にできるのは仮予約のときだけです");
        }
        return Optional.of(new ReservationRequestFailedEvent(reservationId, slotId, reason));
    }

    // ▶ 枠確保済みの予約を却下し、後から席を返せるよう枠 ID を事実に残す
    public ReservationRejectedEvent reject(String rejectedBy, String reason) {
        if (status != ReservationStatus.SLOT_SECURED) {
            throw new IllegalStateException("却下できるのは枠確保済みのときだけです");
        }
        return new ReservationRejectedEvent(reservationId, slotId, rejectedBy, reason);
    }

    // ▶ 仮予約から確定済みまでは取消を受け、完了済みの予約は維持する
    public ReservationCancelledEvent cancel(String reason) {
        if (status != ReservationStatus.TENTATIVE
                && status != ReservationStatus.SLOT_SECURED
                && status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("この予約はキャンセルできません");
        }
        return new ReservationCancelledEvent(reservationId, slotId, reason);
    }

    // ▶ 承認され確定した予約だけを完了に進める
    public ReservationCompletedEvent complete() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("完了にできるのは確定済みのときだけです");
        }
        return new ReservationCompletedEvent(reservationId);
    }

    // ▶ 完了済みなら取消の代わりに、一度だけ調停が必要な事実を作る
    public Optional<ReservationEvent> cancelOverbooked(String reason) {
        return switch (status) {
            case CANCELLED -> Optional.empty();
            case COMPLETED -> overbookingResolutionRequested
                ? Optional.empty()
                : Optional.of(new OverbookingResolutionRequiredEvent(reservationId, slotId));
            case TENTATIVE, SLOT_SECURED, CONFIRMED -> Optional.of(cancel(reason));
        };
    }

    // ▶ 記録された事実だけを使い、遷移後の状態を組み立てる
    public Reservation applyEvent(ReservationEvent event) {
        return switch (event) {
            case ReservationRequestedEvent e -> from(e);
            case ReservationRequestAcceptedEvent _ -> withStatus(ReservationStatus.SLOT_SECURED);
            case ReservationRequestFailedEvent _ -> withStatus(ReservationStatus.CANCELLED);
            case ReservationApprovedEvent _ -> withStatus(ReservationStatus.CONFIRMED);
            case ReservationRejectedEvent _ -> withStatus(ReservationStatus.CANCELLED);
            case ReservationCancelledEvent _ -> withStatus(ReservationStatus.CANCELLED);
            case ReservationCompletedEvent _ -> withStatus(ReservationStatus.COMPLETED);
            case OverbookingResolutionRequiredEvent _ ->
                new Reservation(reservationId, slotId, participantId, status, true);
        };
    }

    private Reservation withStatus(ReservationStatus newStatus) {
        return new Reservation(reservationId, slotId, participantId, newStatus, overbookingResolutionRequested);
    }
}
