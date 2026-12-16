package org.example.cqrsesbooksamples.chapter10._09;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

// ▶ セグメントを分割・統合する対象として用意したサンプル投影
// ▶ @Component：Spring がセグメント操作の例で使う投影を管理する
@Component
// ▶ @ProcessingGroup：Axon がこの投影の購読を sample-projection の処理グループに加える
@ProcessingGroup("sample-projection")
public class SampleProjection {
    // ▶ @EventHandler：Axon が SomethingHappenedEvent を購読する処理として呼ぶ
    @EventHandler
    public void on(SomethingHappenedEvent event) {
        // セグメント運用のデモ用ハンドラ
    }
}
