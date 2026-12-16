package org.example.cqrsesbooksamples.chapter04._34;

// ▶ 引き落とせなかった口座と残高、要求された金額を呼び手に伝える
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(AccountId id, Money balance, Money requested) {
        super("残高不足: account=" + id + ", balance=" + balance.amount() + ", requested=" + requested.amount());
    }
}
