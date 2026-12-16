// 紙面照合: 2.18, 2.33, 2.43
package org.example.cqrsesbooksamples.chapter02._2;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;


// ▶ 集約が残した変更を購読し、GET が読む現在のユーザ一覧を保つ
// ▶ @Component：Spring が UserProjection を作り、Axon が購読先として使う
@Component
public class UserProjection {
    private final UserDataModelRepository repository;

    public UserProjection(UserDataModelRepository repository) {
        this.repository = repository;
    }


    // ▶ @EventHandler：Axon が UserCreatedEvent を購読すると呼び、照会行を作る
    @EventHandler
    public void on(UserCreatedEvent event) {
        // イベントからリードモデルを作成
        var model = new UserDataModel(
            event.userId(),
            event.name(),
            event.email()
        );
        // データベースに保存
        repository.save(model);
    }


    // ▶ @EventHandler：Axon が UserUpdatedEvent を購読すると呼び、既存の照会行を更新する
    @EventHandler
    public void on(UserUpdatedEvent event) {
        // ユーザIDでデータベースから既存のユーザを検索
        var user = repository.findById(event.userId())
            .orElseThrow();

        // ▶ null の項目は変更の指定がないものとして既存値を残す
        // イベントのデータでユーザ情報を更新
        if (event.name() != null) {
            user.setName(event.name());
        }
        if (event.email() != null) {
            user.setEmail(event.email());
        }

        // 更新したユーザ情報を保存
        repository.save(user);
    }


    // ▶ @EventHandler：Axon が UserDeletedEvent を購読すると呼び、照会行を削除する
    @EventHandler
    public void on(UserDeletedEvent event) {
        // ユーザIDを指定してデータベースから物理的に削除
        repository.deleteById(event.userId());
    }
}
