// 紙面照合: 9.7

package org.example.cqrsesbooksamples.chapter09._01.domain.slot;

// ▶ 枠への確保依頼の結果。新規確保・満席・確保済みを区別する
public enum ClaimSlotResult {
    CLAIMED,
    FULL,
    ALREADY_CLAIMED
}
