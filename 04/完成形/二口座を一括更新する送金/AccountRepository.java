package org.example.cqrsesbooksamples.chapter04._34;

import java.util.Optional;

// ▶ 送金サービスが二口座の現在の残高を読み、変更後の状態を保存する窓口
public interface AccountRepository {
    Optional<Account> findById(AccountId id);

    Account save(Account account);
}
