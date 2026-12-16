// 紙面照合: 4.24
package org.example.cqrsesbooksamples.chapter04._28;

import java.util.List;

import org.example.cqrsesbooksamples.chapter04._29.OrderLine;


// ▶ 注文 API の明細を、在庫照会から始める依頼ハンドラへ渡す
public record CreateOrderRequestCommand(List<OrderLine> orderLines) {}
