package org.example.cqrsesbooksamples.chapter04._34;

// ▶ 送金元や送金先を取り違えないための口座識別子
public record AccountId(String value) {
    // ▶ @Override：親の toString を上書きする印。口座 ID を元の文字列で返す
    @Override
    public String toString() {
        return value;
    }
}
