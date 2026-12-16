package org.example.cqrsesbooksamples.chapter06._30;

// ▶ 指定のリストを締め、以降は項目を追加できなくなったことを残す
public record TodoListClosedEvent(String todoListId) {}
