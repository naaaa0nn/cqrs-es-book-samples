// 紙面照合: 3.4
package org.example.cqrsesbooksamples.chapter03._04;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


// ▶ 旧版の行から名前を取り出し、共通のユーザ要約にして返す
// v1のクエリハンドラ（既定で有効）
// ▶ @Component：条件を満たすと Spring が旧版の照会先を管理する
@Component
// ▶ @ConditionalOnProperty：projection.active が v1 または未設定なら登録する
@ConditionalOnProperty(name = "projection.active", havingValue = "v1", matchIfMissing = true)
public class UserQueryHandlerV1 {
    private final UserReadModelV1Repository repository;

    public UserQueryHandlerV1(UserReadModelV1Repository repository) {
        this.repository = repository;
    }

    // ▶ @QueryHandler：Axon が GetUserQuery を受けると呼び、旧版の照会行から UserSummary を返す
    @QueryHandler
    public UserSummary handle(GetUserQuery query) {
        return repository.findById(query.userId())
            .map(model -> new UserSummary(model.getUserId(), model.getName()))
            .orElseThrow();
    }
}
