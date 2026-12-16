package org.example.cqrsesbooksamples.chapter04._37;

// ▶ 入金まで進んだ送金が、完了として確定したことを残す
public record TransferCompletedEvent(TransferId transferId) implements TransferEvent {}
