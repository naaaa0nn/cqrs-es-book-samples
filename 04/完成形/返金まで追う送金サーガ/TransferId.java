package org.example.cqrsesbooksamples.chapter04._37;

// ▶ 口座に起きた事実と送金の進捗を同じ取引に結び付ける識別子
public record TransferId(String value) {
    // ▶ @Override：親の toString を上書きする印。送金 ID を元の文字列で返す
    @Override
    public String toString() {
        return value;
    }
}
