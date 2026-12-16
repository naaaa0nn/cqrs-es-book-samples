package org.example.cqrsesbooksamples.chapter06._01;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.springframework.stereotype.Service;

// 削除済み（旧 6.21）
// ▶ 振込依頼を銀行 API に渡し、受付または呼び出し失敗の事実を公開する
// ▶ @Service：Spring が振込サービスを管理し、銀行 API とイベント送信口を渡す
@Service
public record BankTransferService(
    BankTransferApi bankApi,
    EventGateway eventGateway
) {
    // ▶ @CommandHandler：Axon が RequestBankTransferCommand を受け、銀行振込の依頼処理を呼ぶ
    @CommandHandler
    public void handle(RequestBankTransferCommand command) {
        var transferRequest = new BankTransferRequest(
            command.accountId(),
            command.amount()
        );

        try {
            // ▶ ここで待つのは銀行の受付応答。着金の検知は別の事実として届く
            var response = bankApi.requestTransfer(transferRequest);
            eventGateway.publish(new BankTransferRequestedEvent(
                command.paymentProcessId(),
                response.getTransferId()
            ));
        } catch (BankApiException e) {
            eventGateway.publish(new BankTransferRequestFailedEvent(
                command.paymentProcessId(),
                e.getMessage()
            ));
        }
    }
}
