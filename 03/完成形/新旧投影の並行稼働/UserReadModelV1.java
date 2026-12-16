package org.example.cqrsesbooksamples.chapter03._04;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 旧形式の照会を支える、ID・従来の名前・メールを持つ行
// ▶ @Entity：JPA が旧形式の UserReadModelV1 を行として読み書きする
@Entity
// ▶ @Table：旧版の照会行の JPA の保存先を users_v1 表に指定する
@Table(name = "users_v1")
public class UserReadModelV1 {
    // ▶ @Id：JPA の主キーを userId に指定し、旧版の照会行を特定する
    @Id
    private String userId;
    private String name;
    private String email;

    // ▶ JPA が行を読み戻すときに、値を埋める前の空のオブジェクトを作る
    protected UserReadModelV1() {}

    public UserReadModelV1(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
