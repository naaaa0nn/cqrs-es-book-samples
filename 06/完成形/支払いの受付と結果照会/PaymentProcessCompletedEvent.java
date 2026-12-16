// 紙面照合: 6.14
package org.example.cqrsesbooksamples.chapter06._01;


// ▶ 支払いの完了と対象口座を残し、結果照会の更新や通知の依頼につなぐ
public record PaymentProcessCompletedEvent(
    PaymentProcessId paymentProcessId,
    AccountId accountId
) implements PaymentProcessEvent {
}
