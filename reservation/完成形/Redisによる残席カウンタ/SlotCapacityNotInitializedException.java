package org.example.cqrsesbooksamples.chapter09._21;

// ▶ 確保を頼まれた枠に残席カウンタがなく、判断できないことを伝える
public class SlotCapacityNotInitializedException extends IllegalStateException {
    public SlotCapacityNotInitializedException(String slotId) {
        super("予約枠の残席カウンタが初期化されていません: " + slotId);
    }
}
