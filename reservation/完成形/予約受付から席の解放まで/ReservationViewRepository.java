package org.example.cqrsesbooksamples.chapter09._01.projection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// ▶ 投影と照会が予約の照会行を読み書きする窓口
// ▶ @Repository：Spring に予約の照会行を読み書きする永続化の型であることを示す
@Repository
public interface ReservationViewRepository extends JpaRepository<ReservationView, String> {
    // ▶ @Modifying：Spring Data JPA が照会行の状態を更新する文として実行する
    @Modifying
    // ▶ @Query：このメソッドで実行する JPQL を指定し、対象の予約の照会状態を更新する
    @Query("UPDATE ReservationView r SET r.status = :status WHERE r.reservationId = :reservationId")
    void updateStatus(String reservationId, String status);
}
