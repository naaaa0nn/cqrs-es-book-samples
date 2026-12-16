package org.example.cqrsesbooksamples.chapter03._45;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ 管理操作の対象となるプロセッサに、ユーザ登録の購読先を用意する
// ▶ @Component：Spring が分割・統合の実演に使う購読先を管理する
@Component
// ▶ @ProcessingGroup：この購読先を user-projection に割り当て、処理位置と担当区画をその単位で持つ
@ProcessingGroup("user-projection")
public class UserProjection {
    // ▶ @EventHandler：Axon が UserRegisteredEvent を購読すると、この実演用のメソッドを呼ぶ
    @EventHandler
    public void on(UserRegisteredEvent event) {
        // セグメント分割・マージのデモ用ハンドラ
    }
}
