// 紙面照合: 10.4
package org.example.cqrsesbooksamples.chapter10._08;

import java.util.UUID;


// ▶ テナントと注文 UUID の組で、どのテナントの注文かを識別する
public record OrderId(String tenantId, UUID orderId) implements HasTenantId {
    // ▶ @Override：HasTenantId のメソッドを実装する印。注文 ID が持つテナントを返す
    @Override
    public String getTenantId() {
        return tenantId;
    }
}
