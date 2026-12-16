package org.example.cqrsesbooksamples.chapter02._76;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ▶ 登録履歴を再生して作り直せる、ユーザの名前とメールの照会用の行
// ▶ @Entity：JPA が UserReadModel を行として読み書きする
@Entity
// ▶ @Table：再構築する照会行の JPA の保存先を users_76 表に指定する
@Table(name = "users_76")
public class UserReadModel {
    // ▶ @Id：JPA の主キーを userId に指定し、再構築した行を特定する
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
