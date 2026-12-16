// 紙面照合: 10.4
package org.example.cqrsesbooksamples.chapter10._08;

import org.axonframework.modelling.command.TargetAggregateIdentifier;


// ▶ テナント単位の配送と、注文単位の集約指定を一つの依頼で示す
// コマンドがHasTenantIdを実装し、複合IDへ委譲する
public record TenantScopedCommand(
    // ▶ @TargetAggregateIdentifier：Axon が複合 ID の orderId を使い、宛先の注文集約を特定する
    @TargetAggregateIdentifier OrderId orderId
) implements HasTenantId {
    // ▶ @Override：HasTenantId のメソッドを実装する印。複合 ID からテナントを返す
    @Override
    public String getTenantId() {
        return orderId.getTenantId();
    }
}
