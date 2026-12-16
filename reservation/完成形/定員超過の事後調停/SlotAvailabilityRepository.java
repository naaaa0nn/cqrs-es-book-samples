// 紙面照合: 9.21

package org.example.cqrsesbooksamples.chapter09._24;

// ▶ 定員超過を検出する側が、指定枠の確保数と定員を読む窓口
// 確保数と定員はリードモデルから取得する
public interface SlotAvailabilityRepository {
    long countClaimed(String slotId);
    long getCapacity(String slotId);
}
