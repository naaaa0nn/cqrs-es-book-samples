// 紙面照合: 6.17
package org.example.cqrsesbooksamples.chapter06._01;


// ▶ 銀行が振込依頼を受け付けた事実に、支払い ID と銀行の受付番号を残す
public record BankTransferRequestedEvent(
    PaymentProcessId paymentProcessId,
    String transferId
) {}
