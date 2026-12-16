package org.example.cqrsesbooksamples.chapter07.support;

// ▶ 受付した支払いを後から追うための ID を HTTP の依頼元へ返す
public record PaymentsPostResponse(String paymentProcessId) {}
