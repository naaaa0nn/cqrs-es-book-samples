package org.example.cqrsesbooksamples.chapter09._24;

import org.example.cqrsesbooksamples.chapter09._01.event.SlotClaimedEvent;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

// ▶ 確保した予約を重複なく数え、定員を超えた分は後で調停する枠のモデル
public record ReservationSlot(
    String slotId,
    int capacity,
    Set<String> claimedReservations
) {
    public ReservationSlot(String slotId, int capacity) {
        this(slotId, capacity, Set.of());
    }

    // 削除済み（旧 9.24）
    // ▶ 同じ予約からの確保の再指示は、新しい確保の事実を作らない
    public Optional<SlotClaimedEvent> claimSlot(String reservationId) {
        if (claimedReservations.contains(reservationId)) {
            return Optional.empty();
        }
        // 定員チェックなし — オーバーブッキングを許容
        return Optional.of(new SlotClaimedEvent(slotId, reservationId));
    }

    // ▶ 記録された確保を反映し、席を持つ予約の集合を新しい状態として返す
    public ReservationSlot applyEvent(SlotClaimedEvent event) {
        var newSet = new HashSet<>(claimedReservations);
        newSet.add(event.reservationId());
        return new ReservationSlot(slotId, capacity, Set.copyOf(newSet));
    }
}
