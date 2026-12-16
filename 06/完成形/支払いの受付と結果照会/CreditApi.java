package org.example.cqrsesbooksamples.chapter06._01;

// ▶ カード決済サービスが、外部の決済 API に金額を渡して応答を受ける窓口
public interface CreditApi {
    CreditMakePaymentResponse makePayment(CreditMakePaymentRequest request);
}
