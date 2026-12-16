// 紙面照合: 3.33
package org.example.cqrsesbooksamples.chapter03._21;

import org.axonframework.serialization.upcasting.event.EventUpcasterChain;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


// ▶ 保存済みの登録イベントを読むときに使う、二段階の変換順を指定する
// ▶ @Configuration：Spring がイベント変換の部品定義を読み込む
@Configuration
public class UpcasterConfiguration {

    // ▶ @Bean：Spring がメソッドの戻り値を、1.0→1.1→2.0 の変換チェーンとして登録する
    @Bean
    public EventUpcasterChain eventUpcasterChain() {
        return new EventUpcasterChain(
            new UserRegisteredEventV1ToV1_1Upcaster(),
            new UserRegisteredEventV1_1ToV2Upcaster()
        );
    }
}
