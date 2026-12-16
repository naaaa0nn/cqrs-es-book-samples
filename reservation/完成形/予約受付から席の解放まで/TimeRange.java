// 紙面照合: 9.6

package org.example.cqrsesbooksamples.chapter09._01.domain.slot;

import java.time.LocalTime;

// ▶ 予約枠を作る際に使う、開始時刻と終了時刻の組
public record TimeRange(LocalTime startTime, LocalTime endTime) {}
