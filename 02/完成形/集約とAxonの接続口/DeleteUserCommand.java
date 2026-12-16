package org.example.cqrsesbooksamples.chapter02._19;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 削除判断を依頼するため、アダプターへ対象ユーザを指定する
public record DeleteUserCommand(
    // ▶ @TargetAggregateIdentifier：userId を宛先の集約 ID にし、削除の指示を UserAggregateAdapter に届ける
    @TargetAggregateIdentifier String userId
) {}
