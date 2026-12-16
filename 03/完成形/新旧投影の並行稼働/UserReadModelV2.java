package org.example.cqrsesbooksamples.chapter03._04;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 新形式の照会に使う行。氏名を表示でき、登録日時も保持する
// ▶ @Entity：JPA が新形式の UserReadModelV2 を行として読み書きする
@Entity
// ▶ @Table：新版の照会行の JPA の保存先を users_v2 表に指定する
@Table(name = "users_v2")
public class UserReadModelV2 {
    // ▶ @Id：JPA の主キーを userId に指定し、新版の照会行を特定する
    @Id
    private String userId;
    private String fullName;
    private String email;
    private Instant registeredAt;

    // ▶ JPA が行を読み戻すときに、値を埋める前の空のオブジェクトを作る
    protected UserReadModelV2() {}

    public UserReadModelV2(String userId, String fullName, String email, Instant registeredAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.registeredAt = registeredAt;
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Instant getRegisteredAt() { return registeredAt; }
}
