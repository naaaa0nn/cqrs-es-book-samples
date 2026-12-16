package org.example.cqrsesbooksamples.chapter09._01.projection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

// ▶ 枠の投影が、確保と解放の事実から残席を読み書きする窓口
// ▶ @Repository：Spring に枠の残席を読み書きする永続化の型であることを示す
@Repository
public interface SlotAvailabilityRepository extends JpaRepository<SlotAvailability, String> {
    // ▶ @Modifying：Spring Data JPA が確保に伴う残席の更新として実行する
    @Modifying
    // ▶ @Query：このメソッドで実行する JPQL を指定し、指定枠の残席から一席を引く
    @Query("UPDATE SlotAvailability s SET s.remaining = s.remaining - 1 WHERE s.slotId = :slotId")
    void decrementRemaining(String slotId);

    // ▶ @Modifying：Spring Data JPA が解放に伴う残席の更新として実行する
    @Modifying
    // ▶ @Query：このメソッドで実行する JPQL を指定し、指定枠の残席に一席を戻す
    @Query("UPDATE SlotAvailability s SET s.remaining = s.remaining + 1 WHERE s.slotId = :slotId")
    void incrementRemaining(String slotId);
}
