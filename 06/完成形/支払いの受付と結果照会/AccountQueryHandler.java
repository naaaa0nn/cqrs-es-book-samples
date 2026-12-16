package org.example.cqrsesbooksamples.chapter06._01;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

// ▶ 口座 ID で登録済みの口座を探し、支払い入口で使う照会結果を返す
/**
 * アカウントのリードモデルを模した簡易クエリハンドラ。
 */
// ▶ @Component：Spring が口座照会の受け手を管理し、Axon が検出できる
@Component
public class AccountQueryHandler {
    private final Map<UUID, AccountData> accounts = new ConcurrentHashMap<>();

    public void register(AccountData account) {
        accounts.put(account.accountId(), account);
    }

    // ▶ @QueryHandler：Axon が GetAccountQuery を受けると呼び、指定された口座の有無を返す
    @QueryHandler
    public GetAccountQueryResult handle(GetAccountQuery query) {
        return new GetAccountQueryResult(Optional.ofNullable(accounts.get(query.accountId())));
    }
}
