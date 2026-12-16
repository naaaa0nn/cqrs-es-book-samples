// 紙面照合: 4.30
package org.example.cqrsesbooksamples.chapter04._34;

import java.math.BigDecimal;


// 金額を表す値オブジェクト
// ▶ 残高と送金額の計算に使い、演算のたびに新しい金額を返す
public record Money(BigDecimal amount) {
    // ▶ 生成時も計算結果も、この検査を通して負の金額を防ぐ
    public Money {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("金額は負の値を持てません");
        }
    }

    public Money add(Money other) {
        return new Money(this.amount.add(other.amount));
    }

    public Money subtract(Money other) {
        return new Money(this.amount.subtract(other.amount));
    }

    public boolean isLessThan(Money other) {
        return this.amount.compareTo(other.amount) < 0;
    }

    public Money multiply(int quantity) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(quantity)));
    }
}
