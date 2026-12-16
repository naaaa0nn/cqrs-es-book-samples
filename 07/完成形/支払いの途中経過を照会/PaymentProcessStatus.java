// 紙面照合: 7.2
package org.example.cqrsesbooksamples.chapter07._01;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


// ▶ 支払い ID ごとに、照会で返す現在状態と更新日時を持つ
// ▶ @Entity：JPA が支払い状態を保存できるデータとして扱う
@Entity
// ▶ @Table：JPA が支払い状態を対応付ける表を payment_process_status に指定する
@Table(name = "payment_process_status")
public class PaymentProcessStatus {
    // ▶ @Id：JPA が processId を支払い状態の主キーとして使う
    @Id
    private String processId;

    // ▶ @Enumerated：現在状態を enum の名前で保存する
    @Enumerated(EnumType.STRING)
    private PaymentProcessState currentState;

    private LocalDateTime lastUpdated;

    // ▶ JPA が支払い状態を読み戻すとき、まず空の行オブジェクトを作るために使う
    protected PaymentProcessStatus() {}

    public PaymentProcessStatus(String processId) {
        this.processId = processId;
    }

    public String getProcessId() { return processId; }
    public PaymentProcessState getCurrentState() { return currentState; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }

    public void setProcessId(String processId) { this.processId = processId; }
    public void setCurrentState(PaymentProcessState currentState) { this.currentState = currentState; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
