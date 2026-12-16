package org.example.cqrsesbooksamples.chapter04._27;

import java.util.List;

import org.example.cqrsesbooksamples.chapter04._29.OrderLine;

// ▶ 注文 API が受け取る本文。商品と数量の組を明細ごとに運ぶ
public record CreateOrderRequest(List<OrderLine> orderLines) {}
