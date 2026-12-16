// 紙面照合: 9.20

package org.example.cqrsesbooksamples.chapter09._22;

// ▶ 同じ予約 ID が、同じ親枠では毎回同じサブ枠を選ぶための計算
public class SubSlotRouter {
    private static final int SUB_SLOT_COUNT = 4;

    // ▶ 予約 ID のハッシュから、四つに分けた枠のうち一つの ID を返す
    public String selectSubSlot(String slotId, String reservationId) {
        int index = Math.abs(reservationId.hashCode() % SUB_SLOT_COUNT);
        return slotId + "-sub-" + index;
    }
}
