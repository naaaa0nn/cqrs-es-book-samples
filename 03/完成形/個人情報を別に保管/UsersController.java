// 紙面照合: 3.37
package org.example.cqrsesbooksamples.chapter03._33;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ▶ HTTP の登録を起点に、履歴に必要なユーザ情報と別保管の連絡先を振り分ける
// ▶ @RestController：Spring MVC がユーザ登録を受け、結果を応答本文にする
@RestController
// ▶ @RequestMapping：登録の起点を /users にする
@RequestMapping("/users")
public class UsersController {
    private final PersonalInformationStore personalInfoStore;
    private final CommandGateway commandGateway;

    public UsersController(PersonalInformationStore personalInfoStore, CommandGateway commandGateway) {
        this.personalInfoStore = personalInfoStore;
        this.commandGateway = commandGateway;
    }

    // ▶ @PostMapping：POST /users を新しいユーザの登録へ振り分ける
    @PostMapping
    // ▶ @RequestBody：本文を表示名と個人情報を持つ RegistrationRequest に読む
    public CompletableFuture<String> registerUser(@RequestBody RegistrationRequest request) {
        // 先に個人情報を保存（ストアが暗号化する）
        var personalInfo = new PersonalInformation(
            request.email(),
            request.phoneNumber(),
            request.address()
        );
        var personalInfoId = personalInfoStore.store(personalInfo);

        // 保存された識別子を使ってコマンドを作成
        var command = new RegisterUserCommand(
            UUID.randomUUID().toString(),  // userId
            personalInfoId,                // 個人情報の参照ID
            request.displayName()          // 公開表示名
        );

        // ▶ 呼び出し元にはコマンドの結果を表す Future を返す。投影の完了は待たない
        return commandGateway.send(command);
    }
}
