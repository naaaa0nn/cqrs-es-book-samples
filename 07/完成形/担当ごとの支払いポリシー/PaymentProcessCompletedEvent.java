package org.example.cqrsesbooksamples.chapter07._01;

import org.example.cqrsesbooksamples.chapter07.support.PaymentProcessId;

// ▶ 指定した支払いプロセスが完了した事実。完了通知の起点にもなる
public record PaymentProcessCompletedEvent(PaymentProcessId paymentProcessId) implements PaymentProcessEvent {}
