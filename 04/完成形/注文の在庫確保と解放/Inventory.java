// 紙面照合: 4.27
package org.example.cqrsesbooksamples.chapter04._20;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


// Inventoryの実装例
// ▶ 商品ごとに総数と注文別の確保数を持ち、引き当ての可否を決める
public record Inventory(String productId, int totalQuantity, Map<String, Integer> reservations) {
    // ▶ 呼び手が持つマップの変更で確保済み数量が変わらないようにする
    public Inventory {
        reservations = Map.copyOf(reservations);
    }

    public static InventoryCreatedEvent create(String productId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Initial quantity cannot be negative");
        }
        return new InventoryCreatedEvent(productId, quantity);
    }

    public InventoryAddedEvent add(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Added quantity must be positive");
        }
        return new InventoryAddedEvent(productId, quantity);
    }

    public int reservedQuantity() {
        return reservations.values().stream().mapToInt(Integer::intValue).sum();
    }

    // ▶ 総在庫から確保済みの数を引き、今回の注文に割り当てられるか決める
    public InventoryEvent reserve(int quantity, String orderId) {
        if (totalQuantity - reservedQuantity() < quantity) {
            return new InventoryReservationFailedEvent(productId, orderId);
        }
        return new InventoryReservedEvent(productId, quantity, orderId);
    }

    public Optional<InventoryReleasedEvent> release(String orderId) {
        var reserved = reservations.get(orderId);
        if (reserved == null) {
            // 予約の記録がない注文（解放済みを含む）は何も起こさない
            return Optional.empty();
        }
        return Optional.of(new InventoryReleasedEvent(productId, reserved, orderId));
    }

    // ▶ 最初の履歴から、注文への確保がまだない在庫を復元する
    public static Inventory applyEvent(InventoryCreatedEvent event) {
        return new Inventory(event.productId(), event.quantity(), Map.of());
    }

    // ▶ 履歴を反映して次の状態を作る。確保失敗では在庫数を動かさない
    public Inventory applyEvent(InventoryEvent event) {
        return switch (event) {
            case InventoryCreatedEvent e -> applyEvent(e);
            case InventoryAddedEvent e ->
                new Inventory(productId, totalQuantity + e.quantity(), reservations);
            case InventoryReservedEvent e ->
                new Inventory(productId, totalQuantity, put(reservations, e.orderId(), e.quantity()));
            case InventoryReleasedEvent e ->
                new Inventory(productId, totalQuantity, remove(reservations, e.orderId()));
            default -> this;
        };
    }

    private static Map<String, Integer> put(Map<String, Integer> reservations, String orderId, int quantity) {
        var next = new HashMap<>(reservations);
        next.put(orderId, quantity);
        return next;
    }

    private static Map<String, Integer> remove(Map<String, Integer> reservations, String orderId) {
        var next = new HashMap<>(reservations);
        next.remove(orderId);
        return next;
    }
}
