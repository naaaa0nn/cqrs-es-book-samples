package org.example.cqrsesbooksamples.chapter09._24;

import org.example.cqrsesbooksamples.chapter09._01.projection.SlotAvailability;
import org.springframework.stereotype.Repository;

// ▶ 残席の投影を、定員超過の調停が使う定員と確保数に変換する
// ▶ @Repository：Spring が調停側から使う残席読み取り部品を管理する
@Repository
public class JpaSlotAvailabilityRepository implements SlotAvailabilityRepository {

    private final org.example.cqrsesbooksamples.chapter09._01.projection.SlotAvailabilityRepository repository;

    public JpaSlotAvailabilityRepository(
            org.example.cqrsesbooksamples.chapter09._01.projection.SlotAvailabilityRepository repository) {
        this.repository = repository;
    }

    // ▶ @Override：調停側の countClaimed を実装する印。定員から残席を引いて確保数を返す
    @Override
    public long countClaimed(String slotId) {
        var availability = get(slotId);
        return availability.getCapacity() - availability.getRemaining();
    }

    // ▶ @Override：調停側の getCapacity を実装する印。投影にある枠の定員を返す
    @Override
    public long getCapacity(String slotId) {
        return get(slotId).getCapacity();
    }

    private SlotAvailability get(String slotId) {
        return repository.findById(slotId)
            .orElseThrow(() -> new IllegalStateException("予約枠が見つかりません: " + slotId));
    }
}
