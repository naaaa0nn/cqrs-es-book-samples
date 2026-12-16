// 紙面照合: 2.26
package org.example.cqrsesbooksamples.chapter02._2;

import org.axonframework.modelling.command.TargetAggregateIdentifier;


// ▶ 指定したユーザの更新を依頼する。名前とメールは投影が使う
public record UpdateUserCommand(
    // ▶ @TargetAggregateIdentifier：userId を更新コマンドの宛先となる集約 ID に指定する
    @TargetAggregateIdentifier String userId,
    String name,
    String email
) {}
