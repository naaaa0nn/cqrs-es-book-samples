package org.example.cqrsesbooksamples.chapter07._09;

import java.time.Instant;

import jakarta.persistence.Embeddable;

// ▶ 追跡履歴の一件。相関した事実の型・イベント ID・発生時刻を持つ
// ▶ @Embeddable：JPA がこの履歴一件を追跡行の構成要素として保存する
@Embeddable
public class TrackedEvent {
    private String eventType;
    private String eventId;
    private Instant occurredAt;

    // ▶ JPA が履歴を読み戻すとき、まず空の履歴オブジェクトを作るために使う
    protected TrackedEvent() {}

    public TrackedEvent(String eventType, String eventId, Instant occurredAt) {
        this.eventType = eventType;
        this.eventId = eventId;
        this.occurredAt = occurredAt;
    }

    public String getEventType() { return eventType; }
    public String getEventId() { return eventId; }
    public Instant getOccurredAt() { return occurredAt; }
}
