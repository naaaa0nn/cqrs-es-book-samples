package org.example.cqrsesbooksamples.chapter03._68;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;

import org.axonframework.eventhandling.gateway.EventGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 失敗時はトークンが進まず同じイベントから再開され、成功時のみトークンが進むことを検証する。
 */
// ▶ @SpringBootTest：Spring Boot のテスト環境を起動し、H2 と pooled の retry-projection を使う
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:chapter03_68;DB_CLOSE_DELAY=-1",
        "axon.eventhandling.processors.retry-projection.mode=pooled"
})
// ▶ 一時障害を起こす購読先に登録イベントを渡し、後続まで処理できるか確かめる
class TokenAdvanceOnSuccessTest {
    // ▶ @Autowired：Spring がテストで登録イベントを発行する EventGateway を渡す
    @Autowired
    private EventGateway eventGateway;

    // ▶ @Autowired：Spring が試行数と処理結果を観察する FlakyUserProjection を渡す
    @Autowired
    private FlakyUserProjection projection;

    // ▶ @Test：JUnit がこのメソッドを実行し、障害後の成功と後続イベントの処理を検査する
    @Test
    void 処理が失敗した場合はトークンが進まず同じイベントから再開される() {
        eventGateway.publish(new UserRegisteredEvent("user-1", "John"));

        // 2回失敗したあと、3回目の配信で成功する（同じイベントが再配信されている）
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
            assertThat(projection.processedUserIds()).containsExactly("user-1"));
        assertThat(projection.attempts()).isGreaterThanOrEqualTo(3);

        // 成功してトークンが進んだあとは、同じイベントが再処理されない
        eventGateway.publish(new UserRegisteredEvent("user-2", "Jane"));
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
            assertThat(projection.processedUserIds()).containsExactly("user-1", "user-2"));
    }
}
