package org.example.cqrsesbooksamples.chapter02._2;

import org.example.cqrsesbooksamples.chapter02.config.FullyQualifiedBeanNameGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ▶ ユーザの書き込みと照会を受けられるよう、Spring Boot を起動する
// ▶ @SpringBootApplication：Spring Boot の起動設定にし、探索した部品の名前を指定の生成器で決める
@SpringBootApplication(nameGenerator = FullyQualifiedBeanNameGenerator.class)
public class UserCrudApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserCrudApplication.class, args);
    }
}
