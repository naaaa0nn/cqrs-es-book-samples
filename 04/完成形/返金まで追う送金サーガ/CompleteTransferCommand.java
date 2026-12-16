package org.example.cqrsesbooksamples.chapter04._37.commands;

import org.example.cqrsesbooksamples.chapter04._37.TransferId;

// ▶ 送金先への入金を確認したサーガが、該当する送金の完了を依頼する
public record CompleteTransferCommand(TransferId transferId) {}
