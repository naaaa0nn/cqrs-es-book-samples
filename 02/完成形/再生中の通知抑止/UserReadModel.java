package org.example.cqrsesbooksamples.chapter02._75;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 登録イベントを処理済みであることを、ユーザの照会用の行として保持する
// ▶ @Entity：JPA が UserReadModel を行として読み書きする
@Entity
// ▶ @Table：登録を反映する JPA の保存先を users_75 表に指定する
@Table(name = "users_75")
public class UserReadModel {
    // ▶ @Id：JPA の主キーを userId に指定し、登録を反映した行を特定する
    @Id
    private String userId;
    private String name;
    private String email;

    // ▶ JPA が行を読み戻すとき、項目を埋める前に空の行オブジェクトを作る
    protected UserReadModel() {}

    public UserReadModel(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
