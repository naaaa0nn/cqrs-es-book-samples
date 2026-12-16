// 検証補助: 4.25
package org.example.cqrsesbooksamples.chapter04._29;

import java.util.List;


// ▶ 新規注文と商品別にまとめた明細を残し、サーガの確保依頼の起点になる
public record OrderCreatedEvent(
    String orderId,
    List<OrderLine> orderLines
) implements OrderEvent {}
