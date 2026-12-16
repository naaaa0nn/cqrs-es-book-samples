package org.example.cqrsesbooksamples.chapter06._01;

// ▶ 銀行 API が返す振込依頼の受付番号を、振込サービスに渡す
public class BankTransferResponse {
    private final String transferId;

    public BankTransferResponse(String transferId) {
        this.transferId = transferId;
    }

    public String getTransferId() {
        return transferId;
    }
}
