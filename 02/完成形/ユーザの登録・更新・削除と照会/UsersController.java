// 紙面照合: 2.23
package org.example.cqrsesbooksamples.chapter02._2;

import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ▶ HTTP の照会を受け、投影済みのユーザを公開用の応答に変える
// ▶ @RestController：Spring MVC が照会を受け、UserGetResponse を応答本文にする
@RestController
// ▶ @RequestMapping：ユーザ照会の起点を /users にそろえる
@RequestMapping("/users")
public class UsersController {
    private final QueryGateway queryGateway;  // クエリを実行するためのゲートウェイ

    public UsersController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    // ▶ @GetMapping：GET /users/{userId} を1件の照会へ振り分ける
    @GetMapping("/{userId}")
    // ▶ @PathVariable：Spring MVC が URL の userId を照会対象の引数に渡す
    public UserGetResponse get(@PathVariable String userId) {
        // ユーザ検索クエリを作成
        var query = new FindUserQuery(userId);

        // クエリを実行して結果を取得
        // ▶ 照会ハンドラの結果が返るまで待つ。参照時点の投影が対象になる
        var result = queryGateway.query(query, FindUserQueryResult.class).join();

        // 結果が存在しない場合は404エラー
        var user = result.user().orElseThrow(NotFoundException::new);

        // レスポンスを作成して返却
        return new UserGetResponse(user.getUserId(), user.getName());
    }
}
