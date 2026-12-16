package org.example.cqrsesbooksamples.chapter04._40;

import org.example.cqrsesbooksamples.chapter04._34.Money;

// ▶ 追加した明細と追加後の合計を一つの事実にまとめ、復元に使う
public record InvoiceLineAddedEvent(
    InvoiceId invoiceId,
    ProductId productId,
    int quantity,
    Money unitPrice,
    Money newTotalAmount
) {}
