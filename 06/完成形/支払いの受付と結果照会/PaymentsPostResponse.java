// 紙面照合: 6.1
package org.example.cqrsesbooksamples.chapter06._01;


// ▶ 受付が済んだ支払いを、呼び手が ID で識別できるようにする HTTP 応答
public record PaymentsPostResponse(String paymentProcessId) {}
