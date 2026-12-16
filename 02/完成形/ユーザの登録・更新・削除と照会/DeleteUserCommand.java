// 紙面照合: 2.35
package org.example.cqrsesbooksamples.chapter02._2;

import org.axonframework.modelling.command.TargetAggregateIdentifier;


// ▶ ユーザ ID で削除先を選び、集約に削除の判断を依頼する
public record DeleteUserCommand(
    // ▶ @TargetAggregateIdentifier：userId を削除コマンドの宛先となる集約 ID に指定する
    @TargetAggregateIdentifier String userId
) {}
