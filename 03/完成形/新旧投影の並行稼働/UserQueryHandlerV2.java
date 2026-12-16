// 紙面照合: 3.4
package org.example.cqrsesbooksamples.chapter03._04;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


// ▶ 新版の行から氏名を取り出し、共通のユーザ要約にして返す
// v2のクエリハンドラ（projection.active=v2 で有効化）
// ▶ @Component：条件を満たすと Spring が新版の照会先を管理する
@Component
// ▶ @ConditionalOnProperty：projection.active が v2 のときにだけ登録する
@ConditionalOnProperty(name = "projection.active", havingValue = "v2")
public class UserQueryHandlerV2 {
    private final UserReadModelV2Repository repository;

    public UserQueryHandlerV2(UserReadModelV2Repository repository) {
        this.repository = repository;
    }

    // ▶ @QueryHandler：Axon が GetUserQuery を受けると呼び、新版の照会行から UserSummary を返す
    @QueryHandler
    public UserSummary handle(GetUserQuery query) {
        return repository.findById(query.userId())
            .map(model -> new UserSummary(model.getUserId(), model.getFullName()))
            .orElseThrow();
    }
}
