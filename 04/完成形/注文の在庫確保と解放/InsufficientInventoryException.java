package org.example.cqrsesbooksamples.chapter04._27;

// ▶ 注文前の照会で数量が足りなかった商品を呼び手に知らせる
public class InsufficientInventoryException extends RuntimeException {
    public InsufficientInventoryException(String productId) {
        super("Insufficient inventory for product: " + productId);
    }
}
