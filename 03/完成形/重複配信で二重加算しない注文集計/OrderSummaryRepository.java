package org.example.cqrsesbooksamples.chapter03._66;

// ▶ 注文集計の投影が、月ごとの集計結果を読み書きする窓口
public interface OrderSummaryRepository {
    OrderSummary findByMonth(String month);

    OrderSummary save(OrderSummary summary);
}
