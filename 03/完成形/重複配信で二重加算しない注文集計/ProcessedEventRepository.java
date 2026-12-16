package org.example.cqrsesbooksamples.chapter03._66;

// ▶ 投影が再配信を判定し、加算済みになったイベント ID を記録する窓口
public interface ProcessedEventRepository {
    boolean existsByEventId(String eventId);

    ProcessedEvent save(ProcessedEvent processedEvent);
}
