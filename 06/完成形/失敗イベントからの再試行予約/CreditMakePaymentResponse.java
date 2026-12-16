package org.example.cqrsesbooksamples.chapter06._01;

// ▶ API 呼び出しの HTTP 結果と、業務上の決済承認を別々に伝える
public record CreditMakePaymentResponse(int statusCode, boolean accepted) {}
