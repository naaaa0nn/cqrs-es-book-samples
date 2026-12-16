package org.example.cqrsesbooksamples.chapter09._01.api;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.ApproveReservationCommand;
import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.CancelReservationCommand;
import org.example.cqrsesbooksamples.chapter09._01.domain.slot.CreateReservationSlotCommand;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

// ▶ 枠作成・承認・取消を HTTP で受け付け、各コマンドの結果まで待つ
// ▶ @RestController：Spring MVC が枠と予約の操作を扱い、戻り値があれば HTTP の本文に書くクラスにする
@RestController
public class ReservationOperationsController {
    private final CommandGateway commandGateway;

    public ReservationOperationsController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    // ▶ @PostMapping：POST /reservation-slots を新しい枠の作成に振り分ける
    @PostMapping("/reservation-slots")
    // ▶ @ResponseStatus：枠作成が成功したら、発行した ID を HTTP 201 で返す
    @ResponseStatus(HttpStatus.CREATED)
    // ▶ @RequestBody：本文を日時と定員を含む SlotRequest に変換する
    public SlotCreatedResponse createSlot(@RequestBody SlotRequest request) {
        var slotId = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateReservationSlotCommand(slotId, request.slotDate(),
            request.startTime(), request.endTime(), request.capacity()));
        return new SlotCreatedResponse(slotId);
    }

    // ▶ @PostMapping：予約 ID 付きの approve への POST を承認に振り分ける
    @PostMapping("/reservations/{reservationId}/approve")
    // ▶ @ResponseStatus：承認が成功したら本文なしの HTTP 204 を返す
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // ▶ @PathVariable：URL の reservationId を承認する予約の ID として受け取る
    // ▶ @RequestBody：本文を承認者を含む ApprovalRequest に変換する
    public void approve(@PathVariable String reservationId, @RequestBody ApprovalRequest request) {
        commandGateway.sendAndWait(new ApproveReservationCommand(reservationId, request.approvedBy()));
    }

    // ▶ @PostMapping：予約 ID 付きの cancel への POST を取消に振り分ける
    @PostMapping("/reservations/{reservationId}/cancel")
    // ▶ @ResponseStatus：取消が成功したら本文なしの HTTP 204 を返す
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // ▶ @PathVariable：URL の reservationId を取り消す予約の ID として受け取る
    // ▶ @RequestBody：本文を理由を含む CancellationRequest に変換する
    public void cancel(@PathVariable String reservationId, @RequestBody CancellationRequest request) {
        commandGateway.sendAndWait(new CancelReservationCommand(reservationId, request.reason()));
    }

    // ▶ @ExceptionHandler：Spring MVC が IllegalArgumentException のときに呼び、入力不備として扱う
    @ExceptionHandler(IllegalArgumentException.class)
    // ▶ @ResponseStatus：入力不備に HTTP 400 を返す
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public void invalidInput() {}

    // ▶ @ExceptionHandler：Spring MVC が IllegalStateException のときに呼び、状態の競合として扱う
    @ExceptionHandler(IllegalStateException.class)
    // ▶ @ResponseStatus：この状態エラーに HTTP 409 を返す
    @ResponseStatus(HttpStatus.CONFLICT)
    public void invalidTransition() {}

    // ▶ @ExceptionHandler：Spring MVC が AggregateNotFoundException のときに呼び、対象なしとして扱う
    @ExceptionHandler(AggregateNotFoundException.class)
    // ▶ @ResponseStatus：対象の集約が見つからなければ HTTP 404 を返す
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void notFound() {}

    // ▶ 枠作成の HTTP 入力。日付・開始と終了の時刻・定員を受け取る
    public record SlotRequest(LocalDate slotDate, LocalTime startTime, LocalTime endTime, int capacity) {
        public SlotRequest {
            if (slotDate == null || startTime == null || endTime == null) {
                throw new IllegalArgumentException("予約枠の日付と開始・終了時刻は必須です");
            }
        }
    }

    // ▶ 枠が作られた後、操作の依頼元に新しい枠 ID を返す
    public record SlotCreatedResponse(String slotId) {}
    // ▶ 予約の承認依頼で、承認者として記録する値を受け取る
    public record ApprovalRequest(String approvedBy) {}
    // ▶ 予約の取消依頼で、取消の事実に残す理由を受け取る
    public record CancellationRequest(String reason) {}
}
