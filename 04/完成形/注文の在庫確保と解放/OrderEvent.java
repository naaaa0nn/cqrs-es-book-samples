// 検証補助: 4.25
package org.example.cqrsesbooksamples.chapter04._29;


// ▶ 注文の履歴を作成・確定・取消の三つに限定し、復元時に扱う事実を揃える
public sealed interface OrderEvent permits OrderCreatedEvent, OrderCompletedEvent, OrderCancelledEvent {
    String orderId();
}
