package org.example.cqrsesbooksamples.chapter07._09;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 同じ相関 ID で届いたイベントと、最後に観測した支払いの状態を持つ
// ▶ @Entity：JPA が支払いの追跡行を永続化する
@Entity
// ▶ @Table：JPA が追跡行を対応付ける表を payment_process_tracker に指定する
@Table(name = "payment_process_tracker")
public class PaymentProcessTracker {
    // ▶ @Id：JPA が相関 ID の processId を追跡行の主キーとして使う
    @Id
    private String processId;
    private String currentStatus;
    private String lastEventId;
    private Instant lastUpdated;

    // ▶ @ElementCollection：JPA が履歴を追跡行に属する値の一覧として保存し、行の取得時に読み込む
    @ElementCollection(fetch = FetchType.EAGER)
    private List<TrackedEvent> events = new ArrayList<>();

    public String getProcessId() { return processId; }
    public String getCurrentStatus() { return currentStatus; }
    public String getLastEventId() { return lastEventId; }
    public Instant getLastUpdated() { return lastUpdated; }
    public List<TrackedEvent> getEvents() { return events; }

    public void setProcessId(String processId) { this.processId = processId; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }
    public void setLastEventId(String lastEventId) { this.lastEventId = lastEventId; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
