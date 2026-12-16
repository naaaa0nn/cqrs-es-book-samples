package org.example.cqrsesbooksamples.chapter09._01.event;

// ▶ 完了済みの予約が定員を超え、自動取消に代えて調停が必要になった事実
public record OverbookingResolutionRequiredEvent(String reservationId, String slotId) implements ReservationEvent {}
