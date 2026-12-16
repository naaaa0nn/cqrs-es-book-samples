// 紙面照合: 9.4

package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 予約の履歴に記録できる事実を列挙し、状態の復元で各種類を扱えるようにする
public sealed interface ReservationEvent permits
        ReservationRequestedEvent,
        ReservationRequestAcceptedEvent,
        ReservationRequestFailedEvent,
        ReservationApprovedEvent,
        ReservationRejectedEvent,
        ReservationCancelledEvent,
        ReservationCompletedEvent,
        OverbookingResolutionRequiredEvent {}
