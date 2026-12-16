package org.example.cqrsesbooksamples.chapter02._17;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 名前とメールを渡し、新しいユーザの履歴を始める指示
record CreateUserCommand(String name, String email) {}

// ▶ 既存ユーザの履歴に、更新後の名前とメールを残す指示
record UpdateUserCommand(
    // ▶ @TargetAggregateIdentifier：userId を宛先の集約 ID にし、そのユーザの履歴に続ける更新を届ける
    @TargetAggregateIdentifier String userId,
    String name,
    String email
) {}
