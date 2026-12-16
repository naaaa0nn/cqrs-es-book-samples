package org.example.cqrsesbooksamples.chapter02._19;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 指定したユーザの名前とメールの更新をアダプターに依頼する
public record UpdateUserCommand(
    // ▶ @TargetAggregateIdentifier：userId を宛先の集約 ID にし、更新の指示を UserAggregateAdapter に届ける
    @TargetAggregateIdentifier String userId,
    String name,
    String email
) {}
