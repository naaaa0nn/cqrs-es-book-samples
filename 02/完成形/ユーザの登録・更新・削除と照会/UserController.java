// 紙面照合: 2.4, 2.25, 2.34
package org.example.cqrsesbooksamples.chapter02._2;

import java.util.concurrent.CompletableFuture;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ▶ HTTP で受けた書き込みを、ユーザの履歴を扱う集約への指示に変える
// ▶ @RestController：Spring MVC が HTTP の書き込みを受け、戻り値を応答本文にする
@RestController
// ▶ @RequestMapping：登録・更新・削除の URL を /users 配下にそろえる
@RequestMapping("/users")
public class UserController {
    private final CommandGateway commandGateway;  // コマンドを送信するためのゲートウェイ

    public UserController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @PostMapping：POST /users を新規登録へ振り分ける
    @PostMapping
    // ▶ @RequestBody：HTTP 本文を登録用の CreateUserRequest として読む
    public CompletableFuture<String> createUser(@RequestBody CreateUserRequest request) {
        // リクエストからコマンドオブジェクトを作成
        var command = new CreateUserCommand(
            request.name(),
            request.email()
        );
        // ▶ 呼び出し元へ処理結果を表す Future を返す。照会への反映は別に進む
        return commandGateway.send(command);  // コマンドを非同期で送信
    }


    // ▶ @PutMapping：PUT /users/{userId} を指定ユーザの更新へ振り分ける
    @PutMapping("/{userId}")
    public void put(
        // ▶ @PathVariable：Spring MVC が URL の userId を引数に渡し、更新の宛先になる
        @PathVariable String userId,  // 更新対象のユーザID
        // ▶ @RequestBody：HTTP 本文を UpdateUserRequest として読む
        @RequestBody UpdateUserRequest request  // 更新内容
    ) {
        // コマンドオブジェクトを作成
        var command = new UpdateUserCommand(
            userId,
            request.name(),
            request.email()
        );
        // コマンドを同期的に送信
        // ▶ コマンドの結果まで待つ。照会用の行が追いつく時点は別になる
        commandGateway.sendAndWait(command);
    }


    // ▶ @DeleteMapping：DELETE /users/{userId} を指定ユーザの削除へ振り分ける
    @DeleteMapping("/{userId}")
    // ▶ @PathVariable：Spring MVC が URL の userId を引数に渡し、削除の宛先になる
    public void delete(@PathVariable String userId) {
        // 削除コマンドを作成
        var command = new DeleteUserCommand(userId);

        // コマンドを同期的に送信
        // ▶ 照会用の行の削除は、後段の UserProjection が担う
        commandGateway.sendAndWait(command);
    }
}
