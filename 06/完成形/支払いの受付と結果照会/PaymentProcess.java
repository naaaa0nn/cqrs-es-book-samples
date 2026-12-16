package org.example.cqrsesbooksamples.chapter06._01;

import java.math.BigDecimal;

// ▶ 支払いの受付と完了を判断する集約。進行判断に使う口座と状態を保持する
public record PaymentProcess(
    PaymentProcessId paymentProcessId,
    AccountId accountId,
    PaymentProcessStatus status
) {
    public static PaymentProcessAcceptedEvent create(
            PaymentProcessId paymentProcessId,
            AccountId accountId,
            BigDecimal amount,
            PaymentMethod paymentMethod) {
        // ▶ 正の金額なら受付の事実を返し、その事実を受けた側が各支払い手段に進む
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        return new PaymentProcessAcceptedEvent(paymentProcessId, accountId, amount, paymentMethod);
    }

    // ▶ 受付後で完了済みでない場合にだけ、支払い完了の事実を作る
    public PaymentProcessCompletedEvent complete() {
        if (status != PaymentProcessStatus.STARTED) {
            throw new IllegalStateException("Payment process is not in progress");
        }
        return new PaymentProcessCompletedEvent(paymentProcessId, accountId);
    }

    public static PaymentProcess applyEvent(PaymentProcessAcceptedEvent event) {
        return new PaymentProcess(event.paymentProcessId(), event.accountId(), PaymentProcessStatus.STARTED);
    }

    // ▶ 保存された事実を反映し、現在の支払い状態を作る
    public PaymentProcess applyEvent(PaymentProcessEvent event) {
        return switch (event) {
            case PaymentProcessAcceptedEvent e -> applyEvent(e);
            case PaymentProcessCompletedEvent _ ->
                new PaymentProcess(paymentProcessId, accountId, PaymentProcessStatus.COMPLETED);
            default -> throw new IllegalStateException("Unknown event type: " + event);
        };
    }
}
