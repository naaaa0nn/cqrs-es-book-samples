// 紙面照合: 4.20
package org.example.cqrsesbooksamples.chapter04._20;


// 在庫集約の識別子。製品集約のIDと衝突しないよう接頭辞を付けて区別する
// ▶ 商品 ID から作る値で、同じ商品の在庫を入庫・確保・解放で指せる
public record InventoryId(String productId) {
    // ▶ @Override：親の toString を上書きする印。在庫 ID を inventory- 付きで返す
    @Override
    public String toString() {
        return "inventory-" + productId;
    }
}
