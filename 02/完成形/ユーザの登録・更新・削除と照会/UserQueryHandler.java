// 紙面照合: 2.22
package org.example.cqrsesbooksamples.chapter02._2;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;


// ▶ Axon の照会を受け、投影が保存した行からユーザを探す
// ▶ @Component：Spring が照会を担う UserQueryHandler を管理する
@Component
public class UserQueryHandler {
    private final UserDataModelRepository repository;  // リードモデルのリポジトリ

    public UserQueryHandler(UserDataModelRepository repository) {
        this.repository = repository;
    }

    // ▶ @QueryHandler：Axon が FindUserQuery を受けると呼び、照会結果を QueryGateway 側に返す
    @QueryHandler
    public FindUserQueryResult handle(FindUserQuery query) {
        var data = repository.findById(query.userId());
        // ユーザIDでデータベースを検索し、結果を包んで返す
        return new FindUserQueryResult(data);
    }
}
