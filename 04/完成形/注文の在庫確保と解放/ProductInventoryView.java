package org.example.cqrsesbooksamples.chapter04._20;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// 削除済み（旧 4.23）
// ▶ 商品と入庫の投影が更新し、在庫照会が読み出す商品別の行
// ▶ @Entity：JPA の永続化対象に商品別の照会行を登録する
@Entity
// ▶ @Table：JPA が照会行を product_inventory_view 表に対応付ける
@Table(name = "product_inventory_view")
public class ProductInventoryView {
    // ▶ @Id：JPA が商品別の照会行を識別する主キーに productId を使う
    @Id
    private String productId;
    private String name;
    private BigDecimal price;
    private int quantity;

    // ▶ JPA が商品別の照会行を読み戻すとき、まず空のオブジェクトを作るために使う
    protected ProductInventoryView() {}

    public ProductInventoryView(String productId, String name, BigDecimal price, int quantity) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
}
