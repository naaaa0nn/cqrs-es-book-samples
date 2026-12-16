package org.example.cqrsesbooksamples.chapter06._01;

import java.util.UUID;

// ▶ 受付からカード決済・完了・照会まで、同じ支払いを指すための識別子
public record PaymentProcessId(String value) {
    // ▶ 呼び手が値を指定しないとき、新しい支払い用の UUID を発行する
    public PaymentProcessId() {
        this(UUID.randomUUID().toString());
    }

    public String asString() {
        return value;
    }

    // ▶ @Override：親の toString を上書きする印。支払い処理 ID を元の文字列で返す
    @Override
    public String toString() {
        return value;
    }
}
