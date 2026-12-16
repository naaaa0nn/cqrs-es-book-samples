package org.example.cqrsesbooksamples.chapter03._33;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 別保管の個人情報を扱う削除処理から、集約にユーザ削除を依頼する
public record DeleteUserCommand(
    // ▶ @TargetAggregateIdentifier：userId を宛先の集約 ID にし、別保管の消去に続く削除コマンドを届ける
    @TargetAggregateIdentifier String userId
) {}
