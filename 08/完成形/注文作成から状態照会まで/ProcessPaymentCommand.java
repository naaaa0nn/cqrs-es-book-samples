package org.example.cqrsesbooksamples.chapter08._21;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

// ▶ 既存の注文に、指定した金額で支払い処理を依頼する
// ▶ @TargetAggregateIdentifier：Axon が orderId を使い、支払いを処理する注文集約を特定する
public record ProcessPaymentCommand(@TargetAggregateIdentifier String orderId, int amount) {}
