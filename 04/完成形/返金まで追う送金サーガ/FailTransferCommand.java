package org.example.cqrsesbooksamples.chapter04._37.commands;

import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 引き落とし失敗または返金確認後に、送金を理由つきで失敗にする依頼
public record FailTransferCommand(TransferId transferId, String reason) {}
