package org.example.cqrsesbooksamples.chapter09._01.projection;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

// ▶ 枠 ID ごとに開催日・定員・残席を持つ枠の照会行
// ▶ @Entity：JPA が枠の残席の照会行を永続化する
@Entity
// ▶ @Table：JPA が枠の残席を対応付ける表を slot_availability に指定する
@Table(name = "slot_availability")
public class SlotAvailability {
    // ▶ @Id：JPA が slotId を枠の照会行の主キーとして使う
    @Id
    private String slotId;
    private LocalDate slotDate;
    private int capacity;
    private int remaining;

    // ▶ JPA が枠の照会行を読み戻すとき、まず空の行オブジェクトを作るために使う
    protected SlotAvailability() {}

    public SlotAvailability(String slotId, LocalDate slotDate, int capacity, int remaining) {
        this.slotId = slotId;
        this.slotDate = slotDate;
        this.capacity = capacity;
        this.remaining = remaining;
    }

    public String getSlotId() { return slotId; }
    public LocalDate getSlotDate() { return slotDate; }
    public int getCapacity() { return capacity; }
    public int getRemaining() { return remaining; }
}
