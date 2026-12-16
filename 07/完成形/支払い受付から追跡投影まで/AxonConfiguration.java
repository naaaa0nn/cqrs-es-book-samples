// 紙面照合: 7.6
package org.example.cqrsesbooksamples.chapter07._08;

import java.util.List;

import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.messaging.correlation.CorrelationDataProvider;
import org.axonframework.messaging.correlation.MessageOriginProvider;
import org.axonframework.messaging.correlation.MultiCorrelationDataProvider;
import org.axonframework.messaging.correlation.SimpleCorrelationDataProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


// ▶ 支払いの相関 ID とメッセージの由来を後続処理へ引き継ぐ設定
// ▶ @Configuration：Spring に相関データの部品を登録する設定クラスだと示す
@Configuration
public class AxonConfiguration {
    // ▶ @Bean：Spring がメソッドの戻り値を、Axon が使う相関データの部品として登録する
    @Bean
    public CorrelationDataProvider processIdCorrelationDataProvider() {
        // ▶ processId に加え、起点と直前のメッセージをたどる ID を伝える
        return new MultiCorrelationDataProvider<CommandMessage<?>>(
                List.of(
                        new SimpleCorrelationDataProvider("processId"),
                        new MessageOriginProvider()
                )
        );
    }
}
