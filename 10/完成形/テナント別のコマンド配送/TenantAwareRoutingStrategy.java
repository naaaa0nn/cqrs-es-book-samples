// 紙面照合: 10.4
package org.example.cqrsesbooksamples.chapter10._08;

import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.distributed.AnnotationRoutingStrategy;
import org.axonframework.commandhandling.distributed.RoutingStrategy;
import org.springframework.stereotype.Component;


// ▶ 同じテナントを同じ配送キーにまとめるコマンド配送方針
// ▶ @Component：Spring がテナント別の配送方針を部品として管理する
@Component
public class TenantAwareRoutingStrategy implements RoutingStrategy {
    private final RoutingStrategy fallback = AnnotationRoutingStrategy.defaultStrategy();

    // ▶ @Override：RoutingStrategy のメソッドを実装する印。コマンドの配送キーを返す
    @Override
    public String getRoutingKey(CommandMessage<?> command) {
        // ▶ テナントが分かる依頼はテナント単位で束ね、他は Axon の既定に委ねる
        if (command.getPayload() instanceof HasTenantId hasTenantId) {
            return hasTenantId.getTenantId();
        }
        return fallback.getRoutingKey(command);
    }
}
