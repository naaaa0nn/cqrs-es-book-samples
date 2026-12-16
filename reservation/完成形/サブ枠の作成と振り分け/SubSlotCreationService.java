// 紙面照合: 9.19

package org.example.cqrsesbooksamples.chapter09._22;

import org.example.cqrsesbooksamples.chapter09._01.domain.slot.CreateReservationSlotCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

// ▶ 同じ日時に四つのサブ枠を作り、元の定員を均等に配る担当
// ▶ @Service：Spring がサブ枠の作成依頼を出す部品を管理する
@Service
public class SubSlotCreationService {

    private final CommandGateway commandGateway;

    public SubSlotCreationService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public void createSlotWithSubSlots(String slotId, LocalDate date,
            LocalTime start, LocalTime end, int capacity) {
        int subSlotCount = 4;
        // ▶ 正の定員を等分できる場合にだけ、サブ枠の作成を始める
        if (capacity <= 0 || capacity % subSlotCount != 0) {
            throw new IllegalArgumentException("定員には正の4の倍数を指定してください");
        }
        int perSubSlot = capacity / subSlotCount;
        for (int i = 0; i < subSlotCount; i++) {
            // ▶ サブ枠を一つずつ依頼し、各コマンドの処理結果を待って次へ進む
            commandGateway.sendAndWait(
                new CreateReservationSlotCommand(
                    slotId + "-sub-" + i, date, start, end, perSubSlot));
        }
    }
}
