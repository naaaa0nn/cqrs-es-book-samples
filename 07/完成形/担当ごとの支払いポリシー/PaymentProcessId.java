package org.example.cqrsesbooksamples.chapter07.support;

import java.util.UUID;

// ▶ 支払いの進行を識別する値。採番を任されたときは新しい UUID を使う
public record PaymentProcessId(String value) {
    public PaymentProcessId() {
        this(UUID.randomUUID().toString());
    }

    // ▶ @Override：親の toString を上書きする印。支払い ID を文字列で返す
    @Override
    public String toString() {
        return value;
    }
}
