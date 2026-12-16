// 検証補助: 4.25
package org.example.cqrsesbooksamples.chapter04._29;

import java.util.List;


// ▶ 照会を通過した注文明細を、新しい注文集約の作成に渡す
public record CreateOrderCommand(List<OrderLine> orderLines) {}
