package org.example.cqrsesbooksamples.chapter04._20;

// ▶ 商品の在庫に起きた事実を、反映処理に共通の型で渡す
public interface InventoryEvent {
    String productId();
}
