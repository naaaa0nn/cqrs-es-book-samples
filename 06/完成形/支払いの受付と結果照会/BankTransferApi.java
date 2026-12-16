package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 外部の銀行 API に振込を依頼し、受付番号を含む応答を受ける窓口
public interface BankTransferApi {
    BankTransferResponse requestTransfer(BankTransferRequest request) throws BankApiException;
}
