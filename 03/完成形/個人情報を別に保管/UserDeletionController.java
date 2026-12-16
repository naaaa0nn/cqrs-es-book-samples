package org.example.cqrsesbooksamples.chapter03._33;

import java.util.concurrent.CompletableFuture;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// ▶ HTTP の削除を起点に、個人情報の消去とユーザ履歴への削除記録を進める
// ▶ @RestController：Spring MVC が削除を受け、コマンドの結果を応答につなぐ
@RestController
// ▶ @RequestMapping：削除するユーザを /users 配下で指定する
@RequestMapping("/users")
public class UserDeletionController {
    private final CommandGateway commandGateway;
    private final PersonalInformationStore personalInfoStore;
    private final UserProjectionRepository userProjectionRepository;

    public UserDeletionController(CommandGateway commandGateway,
                                  PersonalInformationStore personalInfoStore,
                                  UserProjectionRepository userProjectionRepository) {
        this.commandGateway = commandGateway;
        this.personalInfoStore = personalInfoStore;
        this.userProjectionRepository = userProjectionRepository;
    }

    // ▶ @DeleteMapping：DELETE /users/{userId} を削除処理に振り分ける
    @DeleteMapping("/{userId}")
    // ▶ @PathVariable：Spring MVC が URL の userId を引数に渡す。照会行と削除の宛先を決める
    public CompletableFuture<Void> deleteUser(@PathVariable String userId) {
        var projection = userProjectionRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));

        // 先に個人情報を削除
        personalInfoStore.delete(projection.getPersonalInfoId());

        // その後、削除を示すコマンドを送信
        var command = new DeleteUserCommand(userId);

        // ▶ コマンドの結果は Future で受け、成功時は本文用の値を返さない
        return commandGateway.send(command).thenApply(result -> null);
    }
}
