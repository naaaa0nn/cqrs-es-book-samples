// 紙面照合: 4.31
package org.example.cqrsesbooksamples.chapter04._34;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// アプリケーションサービス
// ▶ 両口座を読み込み、送金の判断と二件の保存を一つの処理に収める
// ▶ @Service：Spring が送金の受付窓口を管理し、呼び手に注入できるようにする
@Service
public class MoneyTransferApplicationService {
    private final AccountRepository accountRepository;
    private final MoneyTransferService transferService = new MoneyTransferService();

    public MoneyTransferApplicationService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    // ▶ @Transactional：Spring 経由の送金で、両口座の取得と保存を一つのトランザクションにする
    @Transactional
    public void transfer(AccountId from, AccountId to, Money amount) {
        Account source = accountRepository.findById(from)
            .orElseThrow(() -> new AccountNotFoundException(from));
        Account target = accountRepository.findById(to)
            .orElseThrow(() -> new AccountNotFoundException(to));

        // ▶ 残高を動かす判断は、永続化を知らない MoneyTransferService に任せる
        transferService.transfer(source, target, amount);

        // ▶ 二件目の保存で実行時例外が出ると、一件目の保存も取り消される
        accountRepository.save(source);
        accountRepository.save(target);
    }
}
