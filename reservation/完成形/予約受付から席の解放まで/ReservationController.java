// 紙面照合: 9.17

package org.example.cqrsesbooksamples.chapter09._20;

import org.example.cqrsesbooksamples.chapter09._01.domain.reservation.RequestReservationCommand;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

// ▶ HTTP で予約の申込を受け取り、後から予約 ID で進捗を返す
// ▶ @RestController：Spring MVC が予約の受付・照会を扱い、結果を HTTP の本文に書くクラスにする
@RestController
// ▶ @RequestMapping：予約受付と照会に /reservations を共通で使う
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationRequestQueue requestQueue;
    private final ReservationStatusQueryService statusQueryService;

    public ReservationController(
            ReservationRequestQueue requestQueue,
            ReservationStatusQueryService statusQueryService) {
        this.requestQueue = requestQueue;
        this.statusQueryService = statusQueryService;
    }

    // ▶ @PostMapping：POST /reservations を新規申込の受付に振り分ける
    @PostMapping
    // ▶ @ResponseStatus：キューへの受付が済んだことを HTTP 202 で返す
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ReservationAcceptedResponse requestReservation(
            // ▶ @RequestBody：HTTP の本文を参加者と枠を含む ReservationRequest に変換する
            @RequestBody ReservationRequest request) {
        var reservationId = UUID.randomUUID().toString();

        // コマンドは直接送らず、受付キューへ積む
        requestQueue.enqueue(
            new RequestReservationCommand(reservationId, request.participantId(), request.slotId()));

        // 受け付けた事実だけを返す
        return new ReservationAcceptedResponse(reservationId);
    }

    // ▶ @GetMapping：予約 ID 付きの GET を予約状態の照会に振り分ける
    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationStatusResponse> getReservation(
            // ▶ @PathVariable：URL の reservationId を照会の引数に渡す
            @PathVariable String reservationId) {
        // ▶ 状態は投影から引く。まだ行がなければ HTTP 404 を返す
        return statusQueryService.findById(reservationId)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
