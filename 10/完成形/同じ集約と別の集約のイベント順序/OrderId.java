package org.example.cqrsesbooksamples.chapter10._03;

// ▶ 注文の作成と更新を、同じ注文の事実として結び付ける値
public record OrderId(String value) {
    // ▶ @Override：親の toString を上書きする印。注文 ID を文字列で返す
    @Override
    public String toString() {
        return value;
    }
}
