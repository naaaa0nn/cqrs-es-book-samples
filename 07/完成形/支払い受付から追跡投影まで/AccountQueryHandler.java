package org.example.cqrsesbooksamples.chapter07.support;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

// ▶ 登録済みの口座をメモリに保持し、支払い前の存在確認に答える
// ▶ @Component：Spring が口座照会の受け手を管理する
@Component
public class AccountQueryHandler {
    private final Map<UUID, AccountData> accounts = new ConcurrentHashMap<>();

    public void register(AccountData account) {
        accounts.put(account.accountId(), account);
    }

    // ▶ @QueryHandler：Axon が GetAccountQuery を受けるとこの処理を呼び、口座の有無を返す
    @QueryHandler
    public GetAccountQueryResult handle(GetAccountQuery query) {
        return new GetAccountQueryResult(Optional.ofNullable(accounts.get(query.accountId())));
    }
}
