package org.example.cqrsesbooksamples.chapter09._20;

import org.example.cqrsesbooksamples.chapter09._01.projection.ReservationViewRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

// ▶ 予約 ID で照会用の行を取得し、HTTP の応答に渡す
// ▶ @Service：Spring が予約状態の照会サービスを管理する
@Service
public class ReservationStatusQueryService {

    private final ReservationViewRepository repository;

    public ReservationStatusQueryService(ReservationViewRepository repository) {
        this.repository = repository;
    }

    // ▶ 投影にまだ行がなければ、HTTP 側が 404 にできるよう空で返す
    public Optional<ReservationStatusResponse> findById(String reservationId) {
        return repository.findById(reservationId)
            .map(ReservationStatusResponse::from);
    }
}
