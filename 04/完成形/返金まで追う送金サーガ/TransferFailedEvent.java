package org.example.cqrsesbooksamples.chapter04._37;

// ▶ どの送金が、どの理由で失敗として確定したかを残す
public record TransferFailedEvent(TransferId transferId, String reason) implements TransferEvent {}
