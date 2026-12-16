// 紙面照合: 4.35
package org.example.cqrsesbooksamples.chapter04._40;

import java.util.ArrayList;
import java.util.List;

import org.example.cqrsesbooksamples.chapter04._34.Money;


// ▶ 請求書の明細と合計を一緒に扱い、明細追加の事実を作る
public class Invoice {
    private final InvoiceId id;
    private final List<InvoiceLine> invoiceLines;
    private Money totalAmount;

    public Invoice(InvoiceId id, List<InvoiceLine> invoiceLines, Money totalAmount) {
        this.id = id;
        this.invoiceLines = invoiceLines;
        this.totalAmount = totalAmount;
    }

    // ▶ 現在の合計に新しい明細分を足し、その結果をイベントに載せて返す
    public InvoiceLineAddedEvent addInvoiceLine(ProductId productId, int quantity, Money unitPrice) {
        var lineTotal = unitPrice.multiply(quantity);
        var newTotal = totalAmount.add(lineTotal);

        // 不変条件: 合計金額は明細行の合計と一致する
        // → 明細追加時に合計を再計算することで保証
        return new InvoiceLineAddedEvent(id, productId, quantity, unitPrice, newTotal);
    }

    // ▶ 確定した事実を反映し、新しい明細と合計を持つ請求書を返す
    public Invoice applyEvent(InvoiceLineAddedEvent event) {
        var newLine = new InvoiceLine(event.productId(), event.quantity(), event.unitPrice());
        var newLines = new ArrayList<>(invoiceLines);
        newLines.add(newLine);
        return new Invoice(id, newLines, event.newTotalAmount());
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public List<InvoiceLine> invoiceLines() {
        return List.copyOf(invoiceLines);
    }
}
