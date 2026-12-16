// 紙面照合: 4.31
package org.example.cqrsesbooksamples.chapter04._34;

// ドメインサービス
// ▶ 別々の口座に対して、送金元の引き落としと送金先の入金を順に行う
public class MoneyTransferService {
    public void transfer(Account source, Account target, Money amount) {
        if (source.getId().equals(target.getId())) {
            throw new IllegalArgumentException("送金元と送金先には別の口座を指定してください");
        }
        // ▶ 残高不足で引き落とせなければ、送金先にはまだ入金していない
        source.withdraw(amount);
        target.deposit(amount);
    }
}
