package org.example.cqrsesbooksamples.chapter07._01;

import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;

// ▶ 支払いについて銀行振込が依頼された事実。進捗の表示に使える
public record BankTransferRequestedEvent(PaymentProcessId paymentProcessId) implements PaymentProcessEvent {}
