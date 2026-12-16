package org.example.cqrsesbooksamples.chapter06._10;

import org.example.cqrsesbooksamples.chapter06._01.ExecuteCreditPaymentCommand;

// ▶ 次の時刻に再送するコマンドを予約し、指定時刻に再送側へ渡すためのイベント
public record ExternalRetryRequestedEvent(ExecuteCreditPaymentCommand command) {}
