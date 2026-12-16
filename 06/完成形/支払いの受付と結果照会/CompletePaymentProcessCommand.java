// 紙面照合: 6.12
package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.modelling.command.TargetAggregateIdentifier;


// ▶ カード承認や着金を受け、指定した支払いを完了するよう依頼する
// ▶ @TargetAggregateIdentifier：Axon が完了先の支払い集約を探す ID に paymentProcessId を使う
public record CompletePaymentProcessCommand(@TargetAggregateIdentifier PaymentProcessId paymentProcessId) {
}
