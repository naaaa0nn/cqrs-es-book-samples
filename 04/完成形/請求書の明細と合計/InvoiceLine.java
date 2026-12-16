package org.example.cqrsesbooksamples.chapter04._40;

import org.example.cqrsesbooksamples.chapter04._34.Money;

// ▶ 請求対象の商品・数量・単価をひとまとめにした明細
public record InvoiceLine(ProductId productId, int quantity, Money unitPrice) {}
