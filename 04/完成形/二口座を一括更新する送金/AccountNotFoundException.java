package org.example.cqrsesbooksamples.chapter04._34;

// ▶ 送金に必要な口座が見つからず、処理を進められないことを伝える
public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(AccountId id) {
        super("口座が見つかりません: " + id);
    }
}
