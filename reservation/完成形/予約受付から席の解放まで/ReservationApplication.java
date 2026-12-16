package org.example.cqrsesbooksamples.chapter09._01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.annotation.Import;
import org.example.cqrsesbooksamples.chapter09._20.ReservationController;
import org.example.cqrsesbooksamples.chapter09._20.ReservationRequestQueue;
import org.example.cqrsesbooksamples.chapter09._20.ReservationStatusQueryService;

// ▶ 予約アプリを起動し、HTTP 受付とキューからの定期送信を組み込む
// ▶ @SpringBootApplication：Spring Boot が設定と予約部品を読み込んで起動する
@SpringBootApplication
// ▶ @Import：予約の HTTP 入口・受付キュー・状態照会を設定に取り込む
@Import({ReservationController.class, ReservationRequestQueue.class, ReservationStatusQueryService.class})
// ▶ @EnableScheduling：Spring が受付キューの定期送信を動かせるようにする
@EnableScheduling
public class ReservationApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReservationApplication.class, args);
    }
}
