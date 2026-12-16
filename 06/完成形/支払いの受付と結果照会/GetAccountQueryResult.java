package org.example.cqrsesbooksamples.chapter06._01;

import java.util.Optional;

// ▶ 登録済みなら口座情報、見つからなければ空の結果を入口に返す
public record GetAccountQueryResult(Optional<AccountData> accountData) {}
