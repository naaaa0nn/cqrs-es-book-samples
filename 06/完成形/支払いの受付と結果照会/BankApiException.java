package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 銀行 API の呼び出し失敗を、振込サービスが理由つきで受け取るための例外
public class BankApiException extends RuntimeException {
    public BankApiException(String message) {
        super(message);
    }
}
