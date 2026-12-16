package org.example.cqrsesbooksamples.chapter07.support;

import java.util.Optional;

// ▶ 口座の照会結果。空なら支払い受付側が口座なしと判断する
public record GetAccountQueryResult(Optional<AccountData> accountData) {}
